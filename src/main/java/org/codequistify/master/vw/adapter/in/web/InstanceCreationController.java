package org.codequistify.master.vw.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.global.util.BasicResponse;
import org.codequistify.master.shared.http.IdempotencyKey;
import org.codequistify.master.vw.adapter.in.web.dto.CreateInstanceRequest;
import org.codequistify.master.vw.adapter.in.web.dto.InstanceCreationResponse;
import org.codequistify.master.vw.application.instance.InstanceCreationResult;
import org.codequistify.master.vw.application.port.in.CreateInstanceUseCase;
import org.codequistify.master.vw.application.port.in.RecreateInstanceUseCase;
import org.codequistify.master.vw.domain.InstanceId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequiredArgsConstructor
@Tag(name = "Virtual Workspace")
public class InstanceCreationController {
    private final CreateInstanceUseCase createInstance;
    private final RecreateInstanceUseCase recreateInstance;

    @Operation(
            summary = "인스턴스 재생성",
            description =
                    """
                    로그인한 플레이어가 소유한 인스턴스를 제거한 뒤 같은 스테이지에 새 인스턴스를 생성합니다.
                    응답에는 WebSocket 접속 주소가 포함됩니다. 준비가 끝나면 접속할 수 있습니다.
                    """,
            responses = {
                @ApiResponse(responseCode = "200", description = "인스턴스 재생성 완료", useReturnTypeSchema = true),
                @ApiResponse(
                        responseCode = "202",
                        description = "인스턴스 재생성 요청 접수. 같은 멱등 키로 접수한 요청의 인스턴스 준비 완료가 확인되지 않았습니다.",
                        useReturnTypeSchema = true),
                @ApiResponse(responseCode = "400", description = "인스턴스 ID 또는 멱등 키 오류"),
                @ApiResponse(responseCode = "404", description = "요청자가 소유한 인스턴스 기록 없음"),
                @ApiResponse(responseCode = "409", description = "교체할 수 없는 인스턴스 상태 또는 재생성 등록 충돌"),
                @ApiResponse(responseCode = "422", description = "다른 인스턴스 교체에 이미 사용한 멱등 키")
            })
    @PostMapping("/vw/instances/{instanceId}/new")
    @LogMonitoring
    public ResponseEntity<InstanceCreationResponse> recreate(
            @AuthenticationPrincipal Player player,
            @PathVariable InstanceId instanceId,
            @Parameter(schema = @Schema(type = "string")) @RequestHeader(IdempotencyKey.HEADER_NAME)
                    IdempotencyKey idempotencyKey) {
        InstanceCreationResult creation =
                recreateInstance.execute(player.getId(), player.getUid(), instanceId, idempotencyKey.value());

        InstanceCreationResponse response =
                new InstanceCreationResponse(creation.instanceId().value(), creation.url(), creation.query());
        if (!creation.ready()) {
            return ResponseEntity.accepted().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "인스턴스 생성",
            responses = {
                @ApiResponse(responseCode = "200", description = "인스턴스 생성 완료", useReturnTypeSchema = true),
                @ApiResponse(
                        responseCode = "202",
                        description = "인스턴스 생성 요청 접수. 같은 멱등 키로 접수한 요청의 인스턴스 준비 완료가 확인되지 않았습니다.",
                        useReturnTypeSchema = true),
                @ApiResponse(responseCode = "409", description = "인스턴스 등록 충돌. 같은 멱등 키로 재요청합니다.")
            })
    @PostMapping("/vw/instances")
    @LogMonitoring
    public ResponseEntity<InstanceCreationResponse> create(
            @AuthenticationPrincipal Player player,
            @Valid @RequestBody CreateInstanceRequest request,
            @Parameter(schema = @Schema(type = "string")) @RequestHeader(IdempotencyKey.HEADER_NAME)
                    IdempotencyKey idempotencyKey) {
        InstanceCreationResult creation =
                createInstance.execute(player.getId(), player.getUid(), request.stageId(), idempotencyKey.value());

        InstanceCreationResponse response =
                new InstanceCreationResponse(creation.instanceId().value(), creation.url(), creation.query());
        if (!creation.ready()) {
            return ResponseEntity.accepted().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    ResponseEntity<BasicResponse> handleMissingIdempotencyKey() {
        return BasicResponse.to(
                new BusinessException(ErrorCode.INVALID_HEADER, HttpStatus.BAD_REQUEST, "멱등 키가 필요합니다."));
    }

    @ExceptionHandler
    ResponseEntity<BasicResponse> handleArgumentTypeMismatch(MethodArgumentTypeMismatchException exception) {
        if (exception.getRequiredType() == InstanceId.class) {
            return BasicResponse.to(
                    new BusinessException(ErrorCode.BLANK_ARGUMENT, HttpStatus.BAD_REQUEST, "인스턴스 ID가 필요합니다."));
        }
        if (exception.getMostSpecificCause() instanceof BusinessException businessException) {
            return BasicResponse.to(businessException);
        }
        return BasicResponse.to(
                new BusinessException(ErrorCode.INVALID_HEADER, HttpStatus.BAD_REQUEST, "멱등 키 형식이 잘못되었습니다."));
    }
}
