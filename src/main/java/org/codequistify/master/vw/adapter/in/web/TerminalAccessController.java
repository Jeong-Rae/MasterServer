package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.vw.application.port.in.GetTerminalAccessUrlUseCase;
import org.codequistify.master.vw.application.terminal.TerminalAccess;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class TerminalAccessController {
    private final GetTerminalAccessUrlUseCase getTerminalAccessUrl;

    @Operation(
            summary = "터미널 접속 정보 조회",
            description = """
                    로그인한 플레이어가 지정한 스테이지의 터미널에 접속할 때 사용할 주소를 조회합니다.
                    `url`에는 `uid`와 `stage` 쿼리 파라미터가 포함되어 있습니다. WebSocket 연결에 `url`을 그대로 사용합니다.
                    `query`는 `?`로 시작하는 전체 쿼리 문자열입니다.
                    """
    )
    @GetMapping("/vw/terminal/access-url/{stage_id}")
    @LogMonitoring
    public TerminalAccess getAccessUrl(@AuthenticationPrincipal Player player, @PathVariable("stage_id") Long stageId) {
        return getTerminalAccessUrl.execute(player, stageId);
    }
}
