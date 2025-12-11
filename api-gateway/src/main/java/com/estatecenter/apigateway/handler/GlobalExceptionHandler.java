package com.estatecenter.apigateway.handler;

import com.estatecenter.apigateway.filter.AuthBeforeFilterFunction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthBeforeFilterFunction.UnauthorizedException.class)
    public ResponseEntity<Void> handleUnauthorizedException(AuthBeforeFilterFunction.UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
