package org.codequistify.master.vw.application.terminal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.shared.fixture.PlayerFixture;
import org.codequistify.master.vw.application.port.in.GetTerminalExistenceUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceLookup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;

@DisplayName("터미널 존재 확인")
class GetTerminalExistenceTest {
    private static final long STAGE_ID = 1L;
    private static final String STAGE_CODE = "S1001";

    @ParameterizedTest(name = "워크스페이스 존재 여부가 {0}이면 응답에 {0}을 담습니다")
    @ValueSource(booleans = {true, false})
    void 워크스페이스의_존재_여부를_터미널_존재_여부로_반환합니다(boolean workspaceExists) {
        StageImageCodeLookup stageImageCodeLookup = Map.of(STAGE_ID, STAGE_CODE)::get;
        VirtualWorkspaceLookup virtualWorkspaceLookup = (playerUid, stageCode) ->
                workspaceExists && PlayerFixture.DEFAULT_UID.equals(playerUid) && STAGE_CODE.equals(stageCode);
        GetTerminalExistenceUseCase useCase = new GetTerminalExistence(stageImageCodeLookup, virtualWorkspaceLookup);
        TerminalExistence expected =
                new TerminalExistence(PlayerFixture.DEFAULT_UID, STAGE_ID, STAGE_CODE, workspaceExists);

        TerminalExistence result = useCase.execute(PlayerFixture.DEFAULT_UID, STAGE_ID);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void 스테이지가_없으면_스테이지_없음_오류를_반환합니다() {
        StageImageCodeLookup stageImageCodeLookup = stageId -> {
            throw new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND);
        };
        VirtualWorkspaceLookup virtualWorkspaceLookup = (playerUid, stageCode) -> false;
        GetTerminalExistenceUseCase useCase = new GetTerminalExistence(stageImageCodeLookup, virtualWorkspaceLookup);

        assertThatThrownBy(() -> useCase.execute(PlayerFixture.DEFAULT_UID, STAGE_ID))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
    }
}
