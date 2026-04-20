package com.renner.bank.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindingResult;
import org.springframework.validation.MapBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void deveTratarIllegalArgumentExceptionComoBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("Erro de argumento");
        ProblemDetail response = handler.handleIllegalArgumentException(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Erro de argumento", response.getDetail());
    }

    @Test
    void deveTratarIllegalStateExceptionComoUnprocessableEntity() {
        IllegalStateException ex = new IllegalStateException("Erro de estado/idempotencia");
        ProblemDetail response = handler.handleIllegalStateException(ex);

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT.value(), response.getStatus());
    }

    @Test
    void deveTratarMethodArgumentNotValidException() {
        BindingResult bindingResult = new MapBindingResult(new HashMap<>(), "request");
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                mock(MethodParameter.class), bindingResult);

        ProblemDetail response = handler.handleValidationExceptions(ex);
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }
}
