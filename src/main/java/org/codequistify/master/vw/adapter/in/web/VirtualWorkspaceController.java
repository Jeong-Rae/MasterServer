package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.domain.AuthenticatedPlayer;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.vw.adapter.in.web.dto.OpenVirtualWorkspaceRequest;
import org.codequistify.master.vw.adapter.in.web.dto.OpenVirtualWorkspaceResponse;
import org.codequistify.master.vw.adapter.in.web.dto.VirtualWorkspaceUrlResponse;
import org.codequistify.master.vw.application.access.VirtualWorkspaceUrlResult;
import org.codequistify.master.vw.application.instance.OpenVirtualWorkspaceResult;
import org.codequistify.master.vw.application.port.in.GetOpendVirtualWorkspaceUrlUseCase;
import org.codequistify.master.vw.application.port.in.OpenVirtualWorkspaceUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class VirtualWorkspaceController {
    private final OpenVirtualWorkspaceUseCase openVirtualWorkspace;
    private final GetOpendVirtualWorkspaceUrlUseCase getOpendVirtualWorkspaceUrl;

    @Operation(summary = "스테이지 VW 열기")
    @PostMapping("/vw")
    @LogMonitoring
    public ResponseEntity<OpenVirtualWorkspaceResponse> open(
            @AuthenticationPrincipal AuthenticatedPlayer player,
            @Valid @RequestBody OpenVirtualWorkspaceRequest request) {
        OpenVirtualWorkspaceResult result =
                openVirtualWorkspace.execute(player.playerId().value(), request.stageId());
        OpenVirtualWorkspaceResponse response = new OpenVirtualWorkspaceResponse(result.ready());
        if (!result.ready()) {
            return ResponseEntity.accepted().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "스테이지 VW 접속 주소 조회")
    @GetMapping("/vw/{stageId}/access")
    @LogMonitoring
    public ResponseEntity<VirtualWorkspaceUrlResponse> getAccessUrl(
            @AuthenticationPrincipal AuthenticatedPlayer player, @PathVariable("stageId") long stageId) {
        VirtualWorkspaceUrlResult access =
                getOpendVirtualWorkspaceUrl.execute(player.playerId().value(), stageId);
        VirtualWorkspaceUrlResponse response = new VirtualWorkspaceUrlResponse(access.url());
        return ResponseEntity.ok(response);
    }
}
