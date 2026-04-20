package com.renner.bank.application.service;

import com.renner.bank.application.port.in.EfetuarTransferenciaUseCase;
import com.renner.bank.application.port.out.ContaRepositoryPort;
import com.renner.bank.application.port.out.IdempotenciaPort;
import com.renner.bank.application.port.out.TransferenciaRepositoryPort;
import com.renner.bank.domain.Conta;
import com.renner.bank.domain.Transferencia;
import com.renner.bank.domain.TransferenciaConcluidaEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class EfetuarTransferenciaService implements EfetuarTransferenciaUseCase {

    private final ContaRepositoryPort contaRepository;
    private final TransferenciaRepositoryPort transferenciaRepository;
    private final IdempotenciaPort idempotenciaPort;
    private final ApplicationEventPublisher eventPublisher;

    public EfetuarTransferenciaService(ContaRepositoryPort contaRepository, TransferenciaRepositoryPort transferenciaRepository, IdempotenciaPort idempotenciaPort, ApplicationEventPublisher eventPublisher) {
        this.contaRepository = contaRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.idempotenciaPort = idempotenciaPort;
        this.eventPublisher = eventPublisher;
    }

    /**
     * @implNote Este serviço faz a orquestração do Casos de Uso.
     * Note a crucial lógica de "OrderLocking" para garantir a prevenção universal
     * contra Deadlocks Lógicos Bancários quando há transações recíprocas simultâneas!
     */
    @Override
    @Transactional
    public Transferencia executar(UUID contaOrigemId, UUID contaDestinoId, BigDecimal valor, String chaveIdempotencia) {

        // 1. Barreira Restritiva de Idempotência Rápida (Redis)
        if (!idempotenciaPort.isChaveNovaEValida(chaveIdempotencia)) {
            throw new IllegalStateException("Requisição interceptada: Esta chave de transferência já foi processada recentemente.");
        }

        /*
         * 2. PREVENÇÃO CATASTRÓFICA DE DEADLOCKS
         * Se Thread 1 envia 10 da Conta A para Conta B. (Tenta travar A depois B)
         * Se Thread 2 envia 20 da Conta B para Conta A simultaneamente. (Tenta travar B depois A)
         * DEADLOCK NO POSTGRES!
         * Solução: Travar a tupla rigorosamente baseado na ordem lexicográfica de seus UUIDs.
         */
        boolean lockAOrigemPrimeiro = contaOrigemId.compareTo(contaDestinoId) < 0;

        Conta lock1 = contaRepository.buscarPorIdComLock(lockAOrigemPrimeiro ? contaOrigemId : contaDestinoId)
                .orElseThrow(() -> new IllegalArgumentException("Conta alvo bloqueadora 1 não encontrada"));

        Conta lock2 = contaRepository.buscarPorIdComLock(lockAOrigemPrimeiro ? contaDestinoId : contaOrigemId)
                .orElseThrow(() -> new IllegalArgumentException("Conta alvo bloqueadora 2 não encontrada"));

        // Definindo posições semânticas após os locks seguros do banco
        Conta origem = lockAOrigemPrimeiro ? lock1 : lock2;
        Conta destino = lockAOrigemPrimeiro ? lock2 : lock1;

        // 3. Passagem pelas Regras Imutáveis de Domínio (DDD Pura!)
        origem.debitar(valor);
        destino.creditar(valor);

        // 4. Efetivação na Persistência
        contaRepository.salvar(origem);
        contaRepository.salvar(destino);

        Transferencia novaTrf = new Transferencia(origem, destino, valor);
        Transferencia trfSalva = transferenciaRepository.salvar(novaTrf);

        // 5. Fire And Forget via Event (assíncrono após o commit)
        eventPublisher.publishEvent(new TransferenciaConcluidaEvent(trfSalva));

        return trfSalva;
    }
}
