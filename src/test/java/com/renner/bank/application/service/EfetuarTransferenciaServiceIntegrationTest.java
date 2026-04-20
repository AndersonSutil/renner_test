package com.renner.bank.application.service;

import com.renner.bank.TestcontainersConfiguration;
import com.renner.bank.application.port.out.ContaRepositoryPort;
import com.renner.bank.domain.Conta;
import com.renner.bank.domain.Transferencia;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Sql(scripts = "/db/migration/V1__init_schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class EfetuarTransferenciaServiceIntegrationTest {

    @Autowired
    private EfetuarTransferenciaService transferService;

    @Autowired
    private ContaRepositoryPort contaRepository;

    @Test
    void deveExecutarTransferenciaDePontaAPontaEAtualizarSaldos() {
        // As contas são carregadas pela migration do Flyway executada no PostgreSQL (Testcontainers)!
        UUID origemId = UUID.fromString("11111111-1111-1111-1111-111111111111"); // Start 1500
        UUID destinoId = UUID.fromString("22222222-2222-2222-2222-222222222222"); // Start 25000

        Transferencia trf = transferService.executar(origemId, destinoId, new BigDecimal("500.00"), "idempotency-hash-test");

        assertNotNull(trf.getId());

        Conta origemAtualizada = contaRepository.buscarPorId(origemId).orElseThrow();
        Conta destinoAtualizada = contaRepository.buscarPorId(destinoId).orElseThrow();

        // 1500 - 500 = 1000
        assertEquals(0, new BigDecimal("1000.00").compareTo(origemAtualizada.getSaldo()));
        // 25000 + 500 = 25500
        assertEquals(0, new BigDecimal("25500.00").compareTo(destinoAtualizada.getSaldo()));
    }
}
