package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.vw.adapter.in.web.dto.ShellAccessResponse;
import org.codequistify.master.vw.application.port.in.GetStageShellAccessUrlUseCase;
import org.codequistify.master.vw.application.shell.ShellAccessResult;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class ShellAccessController {
    private final GetStageShellAccessUrlUseCase getStageShellAccessUrl;

    @Operation(
            summary = "스테이지 쉘 접속 주소 조회",
            description =
                    """
                    로그인한 플레이어가 지정한 스테이지의 VW 쉘에 접속할 주소를 조회합니다.
                    `url`에는 `uid`와 `stage` 쿼리 파라미터가 포함되어 있습니다. WebSocket 연결에 `url`을 그대로 사용합니다.
                    `query`는 `?`로 시작하는 전체 쿼리 문자열입니다.
                    """)
    @GetMapping("/vw/shell/url")
    @LogMonitoring
    public ResponseEntity<ShellAccessResponse> getAccessUrl(
            @AuthenticationPrincipal Player player, @RequestParam Long stageId) {
        ShellAccessResult access = getStageShellAccessUrl.execute(player, stageId);
        return ResponseEntity.ok(new ShellAccessResponse(access.url(), access.query()));
    }
}
