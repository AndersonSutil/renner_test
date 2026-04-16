package com.renner.bank.application.port.out;

/**
 * Porta de Saída (Driven Port) para garantir o bloqueio de requisições duplicadas.
 * A infraestrutura é quem injetará a implementação (ex: via Redis).
 */
public interface IdempotenciaPort {
    /**
     * @return TRUE se a chave for nova/efetivada; FALSE se a chave já tiver sido processada ou estiver em andamento.
     */
    boolean isChaveNovaEValida(String chaveIdempotencia);
}
