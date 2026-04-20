package com.renner.bank.adapter.in.web;

import com.renner.bank.application.port.in.ConsultarContaUseCase;
import com.renner.bank.domain.Conta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contas")
@Tag(name = "Contas", description = "Endpoints para consulta de informações de contas bancárias.")
public class ContaController {

    private final ConsultarContaUseCase consultarContaUseCase;

    public ContaController(ConsultarContaUseCase consultarContaUseCase) {
        this.consultarContaUseCase = consultarContaUseCase;
    }

    @GetMapping("/{id}/saldo")
    @Operation(summary = "Consulta o saldo atual de uma conta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Saldo retornado com sucesso."),
            @ApiResponse(responseCode = "400", description = "Conta não encontrada ou ID inválido.")
    })
    public ResponseEntity<SaldoResponse> obterSaldo(@PathVariable UUID id) {
        Conta conta = consultarContaUseCase.consultar(id);
        return ResponseEntity.ok(new SaldoResponse(conta.getSaldo(), conta.getClienteNome()));
    }
}
