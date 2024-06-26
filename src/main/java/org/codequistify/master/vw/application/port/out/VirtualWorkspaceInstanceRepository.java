package org.codequistify.master.vw.application.port.out;

import java.util.Optional;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

public interface VirtualWorkspaceInstanceRepository {
    /**
     * 해당 플레이어/스테이지의 현재 인스턴스를 조회합니다.
     * 생성 중, 활성, 제거 중인 인스턴스가 조회 대상입니다.
     *
     * <ul>
     *   <li>{@code return Optional.empty():} 해당 플레이어/스테이지의 현재 인스턴스 없음</li>
     * </ul>
     */
    Optional<VirtualWorkspaceInstance> findCurrentByPlayerAndStage(long playerId, long stageId);

    /**
     * 같은 소유자의 다른 스테이지에 동일한 스테이지 코드를 사용하는 현재 인스턴스가 있는지 확인합니다.
     *
     * <ul>
     *   <li>{@code return false:} 해당 소유자의 다른 스테이지에 같은 코드를 사용하는 현재 인스턴스 없음</li>
     * </ul>
     */
    boolean existsCurrentInAnotherStage(long ownerId, long stageId, String stageCode);

    /**
     * 생성이 시작된 인스턴스의 기록을 추가합니다.
     *
     * <ul>
     *   <li>{@code return false:} 같은 ID의 인스턴스 기록이 이미 존재함</li>
     * </ul>
     */
    boolean tryAdd(VirtualWorkspaceInstance instance);

    /** 인스턴스의 현재 상태를 저장합니다. */
    void save(VirtualWorkspaceInstance instance);
}
