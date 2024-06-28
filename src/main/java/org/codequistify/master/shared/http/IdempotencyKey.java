package org.codequistify.master.shared.http;

import java.nio.charset.StandardCharsets;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.springframework.http.HttpStatus;

public record IdempotencyKey(String value) {
    public static final String HEADER_NAME = "Idempotency-Key";
    public static final int MAX_BYTES = 255;

    public IdempotencyKey {
        boolean isMissing = value == null || value.isBlank();
        if (isMissing) {
            throw new BusinessException(ErrorCode.INVALID_HEADER, HttpStatus.BAD_REQUEST, "멱등 키가 필요합니다.");
        }

        boolean isTooLong = value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES;
        if (isTooLong) {
            throw new BusinessException(
                    ErrorCode.INVALID_HEADER, HttpStatus.BAD_REQUEST, "멱등 키는 %d바이트 이하여야 합니다.".formatted(MAX_BYTES));
        }
    }
}
