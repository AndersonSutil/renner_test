package com.renner.bank.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entidade de Domínio Pura (Core Domain).
 * Representa uma Conta Bancária no contexto de Banco Digital.
 *
 * @implNote Esta entidade é completamente agnóstica de infraestrutura (Spring, JPA/Hibernate).
 * Nenhuma anotação de persistência ou framework deve poluir o core domain na Arquitetura Hexagonal.
 * Ela é responsável por manter e garantir a consistência de suas regras restritas de estado (Ex: débito impossível com saldo insuficiente).
 */
public class Conta {

    private final UUID id;
    private final String clienteNome;
    private BigDecimal saldo;
    private final Long version;

    public Conta(UUID id, String clienteNome, BigDecimal saldo) {
        this(id, clienteNome, saldo, 0L);
    }

    public Conta(UUID id, String clienteNome, BigDecimal saldo, Long version) {
        if (saldo == null || saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Saldo inicial não pode ser nulo ou negativo.");
        }
        this.id = id;
        this.clienteNome = clienteNome;
        this.saldo = saldo;
        this.version = version != null ? version : 0L;
    }

    public UUID getId() {
        return id;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public Long getVersion() {
        return version;
    }

    /**
     * Efetua o débito na conta baseada nas regras de negócio financeiras rigorosas.
     *
     * @param valor Valor a ser debitado da conta.
     * @throws IllegalArgumentException caso o valor seja inválido ou o saldo seja insuficiente,
     *                                  protegendo o estado do domínio antes de persistir.
     */
    public void debitar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do débito deve ser maior que zero.");
        }
        if (this.saldo.compareTo(valor) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para efetuar esta transferência.");
        }
        this.saldo = this.saldo.subtract(valor);
    }

    /**
     * Efetua o crédito seguro na conta.
     *
     * @param valor Valor a ser creditado.
     */
    public void creditar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do crédito deve ser maior que zero.");
        }
        this.saldo = this.saldo.add(valor);
    }
}
