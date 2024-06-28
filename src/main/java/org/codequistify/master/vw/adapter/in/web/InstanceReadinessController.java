package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.vw.adapter.in.web.dto.InstanceReadinessResponse;
import org.codequistify.master.vw.application.instance.InstanceReadinessResult;
import org.codequistify.master.vw.application.port.in.CheckInstanceReadinessUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class InstanceReadinessController {
    private final CheckInstanceReadinessUseCase checkInstanceReadiness;

    @Operation(summary = "인스턴스 준비 여부 확인", description = "로그인한 플레이어의 해당 스테이지에서 접속할 준비가 된 인스턴스가 있는지 확인합니다.")
    @GetMapping("/vw/stages/{stageId}/instance-readiness")
    @LogExecutionTime
    public ResponseEntity<InstanceReadinessResponse> getExistence(
            @AuthenticationPrincipal Player player, @PathVariable Long stageId) {
        InstanceReadinessResult readiness = checkInstanceReadiness.execute(player, stageId);
        InstanceReadinessResponse response = new InstanceReadinessResponse(
                readiness.uid(), readiness.stageId(), readiness.stageCode(), readiness.ready());
        return ResponseEntity.ok(response);
    }
}
