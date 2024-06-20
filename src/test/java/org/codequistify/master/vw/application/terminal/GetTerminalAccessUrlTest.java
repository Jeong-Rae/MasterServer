package org.codequistify.master.vw.application.terminal;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.domain.stage.service.StageSearchService;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@DisplayName("터미널 접속 정보 조회")
class GetTerminalAccessUrlTest {
    private StageSearchService stageSearchService;
    private GetTerminalAccessUrl getTerminalAccessUrl;

    @BeforeEach
    void setUp() {
        stageSearchService = mock(StageSearchService.class);
        getTerminalAccessUrl = new GetTerminalAccessUrl(stageSearchService);
    }

    @Test
    void 스테이지가_있으면_UID와_이미지_코드를_소문자로_조립한_접속_정보를_반환합니다() {
        Player player = Player.builder().uid("Player-ABC").build();
        Stage stage = Stage.builder().stageImage(StageImageType.S1001).build();
        given(stageSearchService.getStageById(1L)).willReturn(stage);

        TerminalAccess access = getTerminalAccessUrl.execute(player, 1L);

        assertThat(access.url()).isEqualTo("wss://lab.pol.or.kr?uid=player-abc&stage=s1001");
        assertThat(access.query()).isEqualTo("?uid=player-abc&stage=s1001");
    }

    @Test
    void 스테이지가_없으면_스테이지_없음_오류를_반환합니다() {
        Player player = Player.builder().uid("Player-ABC").build();
        given(stageSearchService.getStageById(1L))
                .willThrow(new BusinessException(ErrorCode.STAGE_NOT_FOUND, HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> getTerminalAccessUrl.execute(player, 1L))
                .isInstanceOfSatisfying(BusinessException.class, failure -> {
                    assertThat(failure.getErrorCode()).isEqualTo(ErrorCode.STAGE_NOT_FOUND);
                    assertThat(failure.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                });
    }
}
