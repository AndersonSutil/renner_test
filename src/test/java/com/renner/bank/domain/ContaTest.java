package com.renner.bank.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContaTest {

    @Test
    void deveDebitarComSucessoQuandoSaldoSuficiente() {
        Conta conta = new Conta(UUID.randomUUID(), "Cliente Teste", new BigDecimal("100.00"));
        conta.debitar(new BigDecimal("30.00"));

        // Assert: 100 - 30 = 70
        assertEquals(0, new BigDecimal("70.00").compareTo(conta.getSaldo()), "Saldo deveria ser 70 apos debito de 30");
    }

    @Test
    void naoDevePermitirDebitoMaiorQueSaldo() {
        Conta conta = new Conta(UUID.randomUUID(), "Cliente Teste", new BigDecimal("50.00"));

        // Exception validation: TDD for Domain Rules
        assertThrows(IllegalArgumentException.class, () -> conta.debitar(new BigDecimal("100.00")),
                "Deveria lancar excecao ao tentar debitar valor maior que o saldo");
    }

    @Test
    void deveCreditarComSucesso() {
        Conta conta = new Conta(UUID.randomUUID(), "Cliente Teste", new BigDecimal("100.00"));
        conta.creditar(new BigDecimal("50.00"));

        assertEquals(0, new BigDecimal("150.00").compareTo(conta.getSaldo()));
    }

    @Test
    void naoDevePermitirSaldoInicialNegativoNaCriacao() {
        assertThrows(IllegalArgumentException.class, () ->
                new Conta(UUID.randomUUID(), "Cliente Teste", new BigDecimal("-10.00"))
        );
    }
}
