package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.vw.application.port.in.GetTerminalExistenceUseCase;
import org.codequistify.master.vw.application.terminal.TerminalExistence;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class TerminalExistenceController {
    private final GetTerminalExistenceUseCase getTerminalExistence;

    @Operation(
            summary = "터미널 존재 확인",
            description = "로그인한 플레이어에게 지정한 스테이지의 터미널이 있는지 확인합니다."
    )
    @GetMapping("/vw/terminal/existence/{stage_id}")
    @LogExecutionTime
    public TerminalExistence getExistence(@AuthenticationPrincipal Player player, @PathVariable("stage_id") Long stageId) {
        return getTerminalExistence.execute(player.getUid(), stageId);
    }
}
