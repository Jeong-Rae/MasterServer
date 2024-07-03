package org.codequistify.master.authn.adapter.in.web.exception;

import org.codequistify.master.authn.adapter.in.web.AuthenticationController;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.global.util.BasicResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = AuthenticationController.class)
class AuthenticationExceptionHandler {
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    private ResponseEntity<BasicResponse> handleArgumentTypeMismatch(MethodArgumentTypeMismatchException exception) {
        ErrorCode errorCode = errorCodeFor(exception);
        BusinessException error = new BusinessException(errorCode, HttpStatus.BAD_REQUEST);

        return ResponseEntity.badRequest().body(BasicResponse.of(error));
    }

    private ErrorCode errorCodeFor(MethodArgumentTypeMismatchException exception) {
        if (exception.getRequiredType() != Provider.class) {
            return ErrorCode.INVALID_REQUEST_PARAMETER;
        }

        return switch (exception.getName()) {
            case "provider" -> ErrorCode.INVALID_OAUTH_PROVIDER;
            default -> ErrorCode.INVALID_REQUEST_PARAMETER;
        };
    }
}
