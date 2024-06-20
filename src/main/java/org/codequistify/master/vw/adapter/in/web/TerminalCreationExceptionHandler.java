package org.codequistify.master.vw.adapter.in.web;

import org.codequistify.master.vw.application.terminal.TerminalCreationInProgressException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TerminalCreationController.class)
public class TerminalCreationExceptionHandler {
    @ExceptionHandler(TerminalCreationInProgressException.class)
    public ResponseEntity<Void> handleTerminalCreationInProgress() {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}
