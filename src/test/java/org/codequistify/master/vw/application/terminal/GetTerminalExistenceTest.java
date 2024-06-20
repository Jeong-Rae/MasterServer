package org.codequistify.master.vw.application.terminal;

import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.TerminalResourceLookup;
import org.codequistify.master.vw.domain.terminal.TerminalResourcePresence;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("터미널 존재 확인")
class GetTerminalExistenceTest {
    @ParameterizedTest(name = "Pod 존재 여부가 {0}이고 Service 존재 여부가 {1}이면 터미널 존재 여부는 {2}입니다.")
    @CsvSource({
            "true, true, true",
            "true, false, false",
            "false, true, false",
            "false, false, false"
    })
    void Pod와_Service가_둘_다_있을_때만_터미널이_있다고_반환합니다(
            boolean podExists, boolean serviceExists, boolean terminalExists) {
        StageImageCodeLookup stageImageCodeLookup = stageId -> "S1001";
        TerminalResourceLookup terminalResourceLookup =
                (playerUid, stageCode) -> new TerminalResourcePresence(podExists, serviceExists);
        GetTerminalExistence useCase = new GetTerminalExistence(stageImageCodeLookup, terminalResourceLookup);

        TerminalExistence result = useCase.execute("Player-ABC", 1L);

        assertThat(result).isEqualTo(new TerminalExistence("Player-ABC", 1L, "S1001", terminalExists));
    }

    @Test
    void 스테이지가_없으면_리소스를_조회하기_전에_스테이지_없음_오류를_반환합니다() {
        StageImageCodeLookup stageImageCodeLookup = stageId -> {
            throw new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND);
        };
        TerminalResourceLookup terminalResourceLookup = mock(TerminalResourceLookup.class);
        GetTerminalExistence useCase = new GetTerminalExistence(stageImageCodeLookup, terminalResourceLookup);

        assertThatThrownBy(() -> useCase.execute("Player-ABC", 1L))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
        verifyNoInteractions(terminalResourceLookup);
    }
}
