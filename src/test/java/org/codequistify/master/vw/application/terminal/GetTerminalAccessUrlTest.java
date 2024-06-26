package org.codequistify.master.vw.application.terminal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.domain.stage.service.StageSearchService;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.shared.fixture.PlayerFixture;
import org.codequistify.master.vw.application.port.in.GetTerminalAccessUrlUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

@DisplayName("터미널 접속 정보 조회")
class GetTerminalAccessUrlTest {
    private static final long STAGE_ID = 1L;

    private StageSearchService stageSearchService;
    private GetTerminalAccessUrlUseCase getTerminalAccessUrl;

    @BeforeEach
    void setUp() {
        stageSearchService = mock(StageSearchService.class);
        getTerminalAccessUrl = new GetTerminalAccessUrl(stageSearchService);
    }

    @Test
    void 스테이지가_있으면_UID와_이미지_코드를_소문자로_조립한_접속_정보를_반환합니다() {
        Player player = Player.builder().uid(PlayerFixture.DEFAULT_UID).build();
        Stage stage = Stage.builder().stageImage(StageImageType.S1001).build();
        when(stageSearchService.getStageById(STAGE_ID)).thenReturn(stage);
        TerminalAccess expectedAccess = new TerminalAccess(
                "wss://lab.pol.or.kr?uid=pol-bddz1t-uubyomamtt&stage=s1001", "?uid=pol-bddz1t-uubyomamtt&stage=s1001");

        TerminalAccess access = getTerminalAccessUrl.execute(player, STAGE_ID);

        assertThat(access).isEqualTo(expectedAccess);
    }

    @Test
    void 스테이지가_없으면_스테이지_없음_오류를_반환합니다() {
        Player player = Player.builder().uid(PlayerFixture.DEFAULT_UID).build();
        when(stageSearchService.getStageById(STAGE_ID))
                .thenThrow(new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> getTerminalAccessUrl.execute(player, STAGE_ID))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
    }
}
