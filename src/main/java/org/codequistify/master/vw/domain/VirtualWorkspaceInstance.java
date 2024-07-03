package org.codequistify.master.vw.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class VirtualWorkspaceInstance {
    private final InstanceId id;
    private final UUID ownerId;
    private final long stageId;

    private InstanceStatus status;
    private Instant updatedAt;
    private Instant provisionedAt;
    private Instant removedAt;

    private VirtualWorkspaceInstance(
            InstanceId id,
            UUID ownerId,
            long stageId,
            InstanceStatus status,
            Instant updatedAt,
            Instant provisionedAt,
            Instant removedAt) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = ownerId;
        this.stageId = stageId;
        this.status = Objects.requireNonNull(status);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.provisionedAt = provisionedAt;
        this.removedAt = removedAt;
    }

    public record CreationStart(VirtualWorkspaceInstance instance, InstanceEvent event) {}

    /** 생성 중인 인스턴스와 생성 요청 이벤트를 반환합니다. */
    public static CreationStart beginCreation(InstanceId id, UUID ownerId, long stageId, Instant startedAt) {
        VirtualWorkspaceInstance instance =
                new VirtualWorkspaceInstance(id, ownerId, stageId, InstanceStatus.CREATING, startedAt, null, null);
        InstanceEvent event = new InstanceEvent(id, InstanceEvent.Type.CREATION_REQUESTED, startedAt);
        return new CreationStart(instance, event);
    }

    public static VirtualWorkspaceInstance restore(
            InstanceId id,
            UUID ownerId,
            long stageId,
            InstanceStatus status,
            Instant updatedAt,
            Instant provisionedAt,
            Instant removedAt) {
        boolean hasCompletedProvisioning = provisionedAt != null;
        boolean hasConfirmedRemoval = removedAt != null;
        boolean hasExpectedTimestamps =
                switch (status) {
                    case CREATING, CREATION_FAILED -> !hasCompletedProvisioning && !hasConfirmedRemoval;
                    case ACTIVE -> hasCompletedProvisioning && !hasConfirmedRemoval;
                    case REMOVING -> !hasConfirmedRemoval;
                    case REMOVED -> hasCompletedProvisioning && hasConfirmedRemoval;
                };
        if (!hasExpectedTimestamps) {
            throw new IllegalArgumentException("인스턴스의 상태와 준비·제거 완료 시각이 일치하지 않습니다: " + status);
        }

        return new VirtualWorkspaceInstance(id, ownerId, stageId, status, updatedAt, provisionedAt, removedAt);
    }

    /**
     * 접속 환경이 준비된 인스턴스를 활성 상태로 전환하고 준비 완료 이벤트를 반환합니다.
     *
     * <ul>
     *   <li>{@code throw IllegalStateException:} 인스턴스가 생성 중인 상태가 아님</li>
     * </ul>
     */
    public InstanceEvent confirmReady(Instant confirmedAt) {
        if (status != InstanceStatus.CREATING) {
            throw new IllegalStateException("생성 중인 인스턴스의 준비만 완료할 수 있습니다: " + status);
        }

        advanceTo(InstanceStatus.ACTIVE, confirmedAt);
        provisionedAt = confirmedAt;
        return new InstanceEvent(id, InstanceEvent.Type.PROVISIONED, confirmedAt);
    }

    /**
     * 인스턴스를 제거 중인 상태로 전환하고 제거 요청 이벤트를 반환합니다.
     *
     * <ul>
     *   <li>{@code throw IllegalStateException:} 인스턴스가 활성 상태나 생성 중인 상태가 아님</li>
     * </ul>
     */
    public InstanceEvent beginRemoval(Instant startedAt) {
        boolean isActive = status == InstanceStatus.ACTIVE;
        boolean isCreating = status == InstanceStatus.CREATING;
        boolean canRequestRemoval = isActive || isCreating;
        if (!canRequestRemoval) {
            throw new IllegalStateException("활성 상태이거나 생성 중인 인스턴스만 제거를 시작할 수 있습니다: " + status);
        }

        advanceTo(InstanceStatus.REMOVING, startedAt);
        return new InstanceEvent(id, InstanceEvent.Type.REMOVAL_REQUESTED, startedAt);
    }

    /**
     * 리소스가 모두 사라진 인스턴스를 제거 완료 상태로 전환합니다.
     *
     * <ul>
     *   <li>{@code throw IllegalStateException:} 인스턴스가 제거 중인 상태가 아님</li>
     *   <li>{@code throw IllegalStateException:} 인스턴스의 준비가 끝나지 않음</li>
     * </ul>
     */
    public void confirmRemoval(Instant confirmedAt) {
        boolean isRemoving = status == InstanceStatus.REMOVING;
        boolean hasCompletedProvisioning = provisionedAt != null;
        boolean canConfirmRemoval = isRemoving && hasCompletedProvisioning;
        if (!canConfirmRemoval) {
            throw new IllegalStateException("준비를 완료했고 제거 중인 인스턴스만 제거를 확정할 수 있습니다: " + status);
        }

        advanceTo(InstanceStatus.REMOVED, confirmedAt);
        removedAt = confirmedAt;
    }

    /** 남은 리소스와 지연된 생성 요청이 반영될 가능성이 모두 사라진 뒤 호출합니다. */
    public void confirmCreationFailure(Instant confirmedAt) {
        boolean isCreating = status == InstanceStatus.CREATING;
        boolean isRemoving = status == InstanceStatus.REMOVING;
        boolean hasCompletedProvisioning = provisionedAt != null;
        boolean canConfirmCreationFailure = (isCreating || isRemoving) && !hasCompletedProvisioning;
        if (!canConfirmCreationFailure) {
            throw new IllegalStateException("준비를 완료하기 전에만 생성 실패로 종료할 수 있습니다: " + status);
        }

        advanceTo(InstanceStatus.CREATION_FAILED, confirmedAt);
    }

    /** 제거 완료나 생성 실패가 확정되었으면 {@code true}를 반환합니다. */
    public boolean hasEnded() {
        return status.hasEnded();
    }

    public InstanceId id() {
        return id;
    }

    public UUID ownerId() {
        return ownerId;
    }

    public long stageId() {
        return stageId;
    }

    public InstanceStatus status() {
        return status;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public boolean hasProvisionedAt() {
        return provisionedAt != null;
    }

    /**
     * 인스턴스의 준비 완료 시각을 반환합니다.
     *
     * <ul>
     *   <li>{@code throw IllegalStateException:} 인스턴스 준비 완료 시각 없음</li>
     * </ul>
     */
    public Instant provisionedAt() {
        if (provisionedAt == null) {
            throw new IllegalStateException("인스턴스 준비 완료 시각이 없습니다.");
        }
        return provisionedAt;
    }

    public boolean hasRemovedAt() {
        return removedAt != null;
    }

    /**
     * 인스턴스의 제거 완료 시각을 반환합니다.
     *
     * <ul>
     *   <li>{@code throw IllegalStateException:} 인스턴스 제거 완료 시각 없음</li>
     * </ul>
     */
    public Instant removedAt() {
        if (removedAt == null) {
            throw new IllegalStateException("인스턴스 제거 완료 시각이 없습니다.");
        }
        return removedAt;
    }

    private void advanceTo(InstanceStatus nextStatus, Instant occurredAt) {
        updatedAt = Objects.requireNonNull(occurredAt);
        status = nextStatus;
    }
}
