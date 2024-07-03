package org.codequistify.master.vw.adapter.in.web.exception;

import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.global.util.BasicResponse;
import org.codequistify.master.vw.adapter.in.web.VirtualWorkspaceController;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = VirtualWorkspaceController.class)
class VirtualWorkspaceExceptionHandler {
    @ExceptionHandler(HttpMessageNotReadableException.class)
    private ResponseEntity<BasicResponse> handleUnreadableRequestBody() {
        return BasicResponse.to(new BusinessException(ErrorCode.INVALID_REQUEST_BODY, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    private ResponseEntity<BasicResponse> handleStageIdTypeMismatch() {
        return BasicResponse.to(new BusinessException(ErrorCode.INVALID_SEARCH_CRITERIA, HttpStatus.BAD_REQUEST));
    }
}
