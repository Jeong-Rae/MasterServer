package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.vw.application.port.in.CreateTerminalUseCase;
import org.codequistify.master.vw.application.terminal.TerminalAccess;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class TerminalCreationController {
    private final CreateTerminalUseCase createTerminal;

    @Operation(
            summary = "터미널 생성",
            description =
                    """
                    로그인한 플레이어의 지정한 스테이지에 터미널을 생성합니다.
                    기존 터미널이 있으면 삭제한 뒤 다시 생성합니다.
                    새 터미널이 준비되면 쿼리 파라미터를 포함한 WebSocket 접속 주소를 반환합니다.
                    """,
            responses = {
                @ApiResponse(responseCode = "200", description = "터미널 생성 성공", useReturnTypeSchema = true),
                @ApiResponse(responseCode = "409", description = "다른 스테이지에 같은 코드를 사용하는 인스턴스가 있습니다."),
                @ApiResponse(responseCode = "429", description = "같은 터미널을 이미 생성 중입니다.", content = @Content)
            })
    @PostMapping("/vw/terminal/stage/{stage_id}")
    @LogMonitoring
    public ResponseEntity<TerminalAccess> create(
            @AuthenticationPrincipal Player player, @PathVariable("stage_id") Long stageId) {
        TerminalAccess terminalAccess = createTerminal.execute(player.getId(), player.getUid(), stageId);
        return ResponseEntity.ok(terminalAccess);
    }
}
