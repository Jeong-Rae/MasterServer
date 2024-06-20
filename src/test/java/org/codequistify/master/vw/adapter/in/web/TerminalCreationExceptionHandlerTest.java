package org.codequistify.master.vw.adapter.in.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("터미널 생성 예외 응답")
class TerminalCreationExceptionHandlerTest {
    @Test
    void 터미널_생성_중_예외를_처리하면_HTTP_429와_빈_본문을_반환합니다() {
        TerminalCreationExceptionHandler handler = new TerminalCreationExceptionHandler();

        ResponseEntity<Void> response = handler.handleTerminalCreationInProgress();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).isNull();
    }
}
