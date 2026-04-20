package com.renner.bank.application.service;

import com.renner.bank.application.port.out.ContaRepositoryPort;
import com.renner.bank.application.port.out.IdempotenciaPort;
import com.renner.bank.application.port.out.TransferenciaRepositoryPort;
import com.renner.bank.domain.Conta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EfetuarTransferenciaServiceTest {

    @Mock
    private ContaRepositoryPort contaRepository;
    @Mock
    private TransferenciaRepositoryPort transferenciaRepository;
    @Mock
    private IdempotenciaPort idempotenciaPort;
    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    private EfetuarTransferenciaService service;

    @BeforeEach
    void setUp() {
        service = new EfetuarTransferenciaService(contaRepository, transferenciaRepository, idempotenciaPort, eventPublisher);
    }

    @Test
    void deveLancarExcecaoQuandoChaveIdempotenciaInvalida() {
        String chave = "repetida";
        when(idempotenciaPort.isChaveNovaEValida(chave)).thenReturn(false);

        Exception exception = assertThrows(IllegalStateException.class, () ->
                service.executar(UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN, chave)
        );

        assertEquals("Requisição interceptada: Esta chave de transferência já foi processada recentemente.", exception.getMessage());
    }

    @Test
    void deveLancarExcecaoQuandoContaOrigemNaoEncontrada() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        String chave = "nova";

        when(idempotenciaPort.isChaveNovaEValida(chave)).thenReturn(true);
        // Simulando que a conta menor (Lexicográfica) não existe
        UUID menorId = id1.compareTo(id2) < 0 ? id1 : id2;
        when(contaRepository.buscarPorIdComLock(menorId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.executar(id1, id2, BigDecimal.TEN, chave)
        );
    }

    @Test
    void deveLancarExcecaoQuandoContaDestinoNaoEncontrada() {
        UUID id1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID id2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String chave = "nova";

        when(idempotenciaPort.isChaveNovaEValida(chave)).thenReturn(true);
        // id1 é menor, então é buscado primeiro
        Conta conta1 = new Conta(id1, "Teste", BigDecimal.valueOf(100));
        when(contaRepository.buscarPorIdComLock(id1)).thenReturn(Optional.of(conta1));
        // id2 (bloqueadora 2) não encontrada
        when(contaRepository.buscarPorIdComLock(id2)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.executar(id1, id2, BigDecimal.TEN, chave)
        );
    }
}
