package com.renner.bank.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de Domínio Pura representando o evento/log transacional de uma Transferência.
 *
 * @implNote Totalmente isolada do banco de dados (Agnóstica a JPA). Modela a relação
 * de transição de saldo entre duas Contas, garantindo o tracking histórico da movimentação e do tempo.
 */
public class Transferencia {

    private final UUID id;
    private final Conta contaOrigem;
    private final Conta contaDestino;
    private final BigDecimal valor;
    private final LocalDateTime dataHora;

    public Transferencia(Conta contaOrigem, Conta contaDestino, BigDecimal valor) {
        if (contaOrigem == null || contaDestino == null) {
            throw new IllegalArgumentException("Contas de origem e destino são obrigatórias.");
        }
        if (contaOrigem.getId().equals(contaDestino.getId())) {
            throw new IllegalArgumentException("Não é permitido transferir valores para a própria conta de origem.");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor transacionado para transferência deve ser estritamente positivo.");
        }

        this.id = UUID.randomUUID();
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.valor = valor;
        this.dataHora = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public Conta getContaOrigem() {
        return contaOrigem;
    }

    public Conta getContaDestino() {
        return contaDestino;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
