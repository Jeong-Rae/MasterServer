package org.codequistify.master.vw.application.terminal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceLookup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;

@DisplayName("터미널 존재 확인")
class GetTerminalExistenceTest {
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void 워크스페이스의_존재_여부를_터미널_존재_여부로_반환합니다(boolean workspaceExists) {
        StageImageCodeLookup stageImageCodeLookup = stageId -> "S1001";
        VirtualWorkspaceLookup virtualWorkspaceLookup = (playerUid, stageCode) -> workspaceExists;
        GetTerminalExistence useCase = new GetTerminalExistence(stageImageCodeLookup, virtualWorkspaceLookup);

        TerminalExistence result = useCase.execute("Player-ABC", 1L);

        assertThat(result).isEqualTo(new TerminalExistence("Player-ABC", 1L, "S1001", workspaceExists));
    }

    @Test
    void 스테이지가_없으면_리소스를_조회하기_전에_스테이지_없음_오류를_반환합니다() {
        StageImageCodeLookup stageImageCodeLookup = stageId -> {
            throw new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND);
        };
        VirtualWorkspaceLookup virtualWorkspaceLookup = mock(VirtualWorkspaceLookup.class);
        GetTerminalExistence useCase = new GetTerminalExistence(stageImageCodeLookup, virtualWorkspaceLookup);

        assertThatThrownBy(() -> useCase.execute("Player-ABC", 1L))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
        verifyNoInteractions(virtualWorkspaceLookup);
    }
}
