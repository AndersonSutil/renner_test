package com.renner.bank.adapter.in.web;

import com.renner.bank.application.port.in.EfetuarTransferenciaUseCase;
import com.renner.bank.domain.Conta;
import com.renner.bank.domain.Transferencia;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferenciaController.class)
class TransferenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EfetuarTransferenciaUseCase efetuarTransferenciaUseCase;

    @Test
    void deveRetornar200QuandoTransferenciaForSucesso() throws Exception {
        UUID origemId = UUID.randomUUID();
        UUID destinoId = UUID.randomUUID();
        BigDecimal valor = new BigDecimal("100.00");
        String idempotencyKey = "key-123";

        Conta origem = new Conta(origemId, "Origem", valor);
        Conta destino = new Conta(destinoId, "Destino", BigDecimal.ZERO);
        Transferencia transferenciaMock = new Transferencia(origem, destino, valor);

        when(efetuarTransferenciaUseCase.executar(eq(origemId), eq(destinoId), any(BigDecimal.class), eq(idempotencyKey)))
                .thenReturn(transferenciaMock);

        String jsonRequest = """
                {
                    "origemId": "%s",
                    "destinoId": "%s",
                    "valor": 100.00
                }
                """.formatted(origemId, destinoId);

        mockMvc.perform(post("/api/v1/transferencias")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTransferenciaAprovada").exists());
    }

    @Test
    void deveRetornar400QuandoRequestForInvalido() throws Exception {
        String jsonInvalido = "{}";

        mockMvc.perform(post("/api/v1/transferencias")
                        .header("Idempotency-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest());
    }
}
