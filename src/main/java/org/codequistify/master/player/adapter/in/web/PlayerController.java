package org.codequistify.master.player.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.domain.AuthenticatedPlayer;
import org.codequistify.master.authn.domain.PlayerRoleType;
import org.codequistify.master.domain.stage.domain.CompletedStatus;
import org.codequistify.master.domain.stage.dto.HeatMapDataPoint;
import org.codequistify.master.domain.stage.dto.PlayerStageProgressResponse;
import org.codequistify.master.domain.stage.service.StageSearchService;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.global.util.BasicResponse;
import org.codequistify.master.player.application.port.in.PlayerCommands;
import org.codequistify.master.player.application.port.in.PlayerQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/players")
@Tag(name = "Player")
public class PlayerController {
    private final PlayerQuery playerQuery;
    private final PlayerCommands playerCommands;
    private final StageSearchService stageSearchService;
    private final Logger LOGGER = LoggerFactory.getLogger(PlayerController.class);

    @LogMonitoring
    @GetMapping("")
    public ResponseEntity<List<PlayerResponse>> getAllPlayerProfiles() {
        List<PlayerResponse> response =
                playerQuery.findAll().stream().map(PlayerResponse::from).toList();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @LogMonitoring
    @Operation(summary = "자신의 profile 조회", description = "자신의 profile 정보를 응답받는다. 자신이란 현재 소유중인 엑세스 토큰에 기반한다.")
    @GetMapping("me/profile")
    public ResponseEntity<PlayerResponse> getMyProfile(@AuthenticationPrincipal AuthenticatedPlayer player) {
        PlayerResponse response = PlayerResponse.from(playerQuery.findById(player.playerId()));

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("me/stages")
    @Operation(
            summary = "자신의 문제풀이 상태를 조회할 수 있다.",
            description = "자신의 문제풀이 상태를 조회할 수 있다. 자신이란 현재 소유중인 엑세스 토큰에 기반한다.\n\n" + "*NOT_COMPLETED*는 허용하지 않는다."
                    + " *uri 정보는 현재 제공되지 않는다.*")
    public ResponseEntity<PlayerStageProgressResponse> getStagesByStatusForPlayer(
            @AuthenticationPrincipal AuthenticatedPlayer player, @RequestParam CompletedStatus status) {
        if (status.equals(CompletedStatus.NOT_COMPLETED)) {
            throw new BusinessException(ErrorCode.INVALID_SEARCH_CRITERIA, HttpStatus.BAD_REQUEST);
        }

        PlayerStageProgressResponse response = new PlayerStageProgressResponse(new ArrayList<>());
        if (status.equals(CompletedStatus.COMPLETED)) {
            response = stageSearchService.getCompletedStagesByPlayerId(player.playerId());
        }
        if (status.equals(CompletedStatus.IN_PROGRESS)) {
            response = stageSearchService.getInProgressStagesByPlayerId(player.playerId());
        }

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("me/heat-map")
    @Operation(summary = "자신의 문제풀이 heatmap 정보 조회", description = "자신의 문제풀이 내역에 대한 heatmap 정보를 조회한다")
    public ResponseEntity<List<HeatMapDataPoint>> getHeatMapPointsForPlayer(
            @AuthenticationPrincipal AuthenticatedPlayer player) {
        List<HeatMapDataPoint> response = stageSearchService.getHeatMapDataPointsByModifiedDate(player.playerId());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "관리자 권한 확인", description = "해당 유저가 관리자 권한을 가지고 있는지 검증합니다.")
    @LogMonitoring
    @GetMapping("me/admin")
    public ResponseEntity<BasicResponse> checkAdminRole(@AuthenticationPrincipal AuthenticatedPlayer player) {
        boolean isAdmin = player.authorities().contains(PlayerRoleType.ADMIN.getRole())
                || player.authorities().contains(PlayerRoleType.SUPER_ADMIN.getRole());

        BasicResponse response = BasicResponse.of(Boolean.toString(isAdmin));
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "비밀번호 재설정", description = "비밀번호를 재설정합니다. 기존 비밀번호 인증이 필요합니다. password에 새로운 비밀번호를 담아 보냅니다.")
    @LogExecutionTime
    @PatchMapping("password")
    public ResponseEntity<BasicResponse> updatePassword(
            @AuthenticationPrincipal AuthenticatedPlayer player, @RequestBody UpdatePasswordRequest request) {
        playerCommands.updatePassword(player.playerId(), request.rawPassword(), request.password());

        LOGGER.info(
                "[updatePassword] 비밀번호 재설정 완료, Player: {}", player.playerId().value());
        BasicResponse response = BasicResponse.of("SUCCESS");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "비밀번호 초기화", description = "비밀번호를 초기화합니다. password에 새로운 비밀번호를 담아 보냅니다.")
    @LogExecutionTime
    @PutMapping("password")
    public ResponseEntity<BasicResponse> resetPassword(
            @AuthenticationPrincipal AuthenticatedPlayer player, @RequestBody UpdatePasswordRequest request) {
        playerCommands.resetPassword(player.playerId(), player.username(), request.password());

        LOGGER.info("[resetPassword] 비밀번호 초기화 완료");
        BasicResponse response = BasicResponse.of("SUCCESS");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "계정 삭제", description = "계정을 삭제합니다. 즉시 해당 계정에 대한 데이터가 소실됩니다. 복구는 불가능합니다.")
    @LogMonitoring
    @DeleteMapping("{playerId}")
    public ResponseEntity<BasicResponse> deletePlayer(
            @AuthenticationPrincipal AuthenticatedPlayer player, @PathVariable UUID playerId) {
        if (!playerId.equals(player.playerId().value())) {
            throw new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        playerCommands.deletePlayer(player.playerId());

        LOGGER.info("[deletePlayer] 계정 삭제 완료, Player: {}", player.playerId().value());
        BasicResponse response = BasicResponse.of("SUCCESS");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
