package com.renner.bank.adapter.in.web;

import com.renner.bank.application.port.in.EfetuarTransferenciaUseCase;
import com.renner.bank.domain.Transferencia;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transferencias")
@Tag(name = "Transferências", description = "Endpoints para efetuar e consultar transferências bancárias com alta concorrência.")
public class TransferenciaController {

    private final EfetuarTransferenciaUseCase efetuarTransferenciaUseCase;

    public TransferenciaController(EfetuarTransferenciaUseCase efetuarTransferenciaUseCase) {
        this.efetuarTransferenciaUseCase = efetuarTransferenciaUseCase;
    }

    @PostMapping
    @Operation(summary = "Efetua uma transferência entre contas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transferência processada, debitada, creditada e salva rigorosamente com sucesso."),
            @ApiResponse(responseCode = "400", description = "Regra de negócio violada pela arquitetura (ex: saldo insuficiente, conta origem nula, valor incorreto)."),
            @ApiResponse(responseCode = "422", description = "Filtro de Idempotência bloqueou um envio duplicado ou em processo transacional em background.")
    })
    public ResponseEntity<TransferenciaResponse> transferir(
            @RequestHeader(value = "Idempotency-Key", required = false) String chaveIdempotencia,
            @Valid @RequestBody TransferenciaRequest request) {

        Transferencia trf = efetuarTransferenciaUseCase.executar(
                request.origemId(), request.destinoId(), request.valor(), chaveIdempotencia);

        return ResponseEntity.ok(new TransferenciaResponse(trf.getId(), trf.getValor(), trf.getDataHora()));
    }
}
