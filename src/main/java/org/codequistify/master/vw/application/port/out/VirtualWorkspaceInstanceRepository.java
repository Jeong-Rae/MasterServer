package org.codequistify.master.vw.application.port.out;

import java.util.Optional;
import java.util.UUID;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

public interface VirtualWorkspaceInstanceRepository {
    Optional<VirtualWorkspaceInstance> findCurrentInstance(UUID ownerId, long stageId);

    /**
     * VW 행을 확보하고 트랜잭션이 끝날 때까지 잠근 뒤 배정된 인스턴스를 조회합니다.
     *
     * <ul>
     *   <li>{@code return Optional.empty():} VW에 배정된 인스턴스 없음</li>
     * </ul>
     */
    Optional<VirtualWorkspaceInstance> findCurrentInstanceForLock(UUID ownerId, long stageId);

    /**
     * VW 행을 잠근 트랜잭션에서 새 인스턴스를 저장하고 VW에 배정합니다.
     *
     * <ul>
     *   <li>{@code return false:} 같은 ID의 인스턴스 기록이 이미 존재함</li>
     * </ul>
     */
    boolean registerCurrentInstance(VirtualWorkspaceInstance instance);

    /** 인스턴스의 현재 상태를 저장합니다. */
    void save(VirtualWorkspaceInstance instance);
}
