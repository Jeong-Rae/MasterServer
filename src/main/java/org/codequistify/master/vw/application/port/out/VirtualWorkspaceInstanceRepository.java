package org.codequistify.master.vw.application.port.out;

import java.util.List;
import java.util.Optional;
import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

public interface VirtualWorkspaceInstanceRepository {
    /**
     * 해당 소유자/스테이지에서 접속 가능 여부를 확인할 후보를 조회합니다.
     * 생성 중, 활성, 제거 중인 인스턴스가 조회 대상입니다.
     *
     * <ul>
     *   <li>{@code return 빈 목록:} 해당 소유자/스테이지의 접속 후보 없음</li>
     * </ul>
     */
    List<VirtualWorkspaceInstance> findConnectionCandidatesByOwnerAndStage(long ownerId, long stageId);

    /**
     * 생성이 시작된 인스턴스의 기록과 멱등 키를 함께 추가합니다.
     *
     * <ul>
     *   <li>{@code return false:} 같은 ID의 인스턴스 기록이 이미 존재함</li>
     *   <li>{@code return false:} 해당 플레이어/스테이지/동작에 같은 키가 이미 등록됨</li>
     *   <li>{@code return false:} 교체 대상에 대한 재생성 기록이 이미 등록됨</li>
     * </ul>
     */
    boolean tryAdd(VirtualWorkspaceInstance instance, String idempotencyKey, InstanceId replacedInstanceId);

    /**
     * 소유자/스테이지/동작 범위에서 멱등 키에 연결된 인스턴스 등록 기록을 조회합니다.
     * 교체 대상 ID의 유무로 생성과 재생성을 구분합니다.
     *
     * <ul>
     *   <li>{@code return Optional.empty():} 해당 범위와 멱등 키에 연결된 등록 기록 없음</li>
     * </ul>
     */
    Optional<RegisteredInstance> findRegistrationByIdempotencyKey(
            long ownerId, long stageId, String idempotencyKey, InstanceId replacedInstanceId);

    Optional<VirtualWorkspaceInstance> findByIdAndOwner(InstanceId instanceId, long ownerId);

    /** 인스턴스의 현재 상태를 저장합니다. */
    void save(VirtualWorkspaceInstance instance);
}
