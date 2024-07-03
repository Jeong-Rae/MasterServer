package org.codequistify.master.vw.adapter.out.persistence;

import java.time.Instant;
import java.util.UUID;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

final class InstancePersistenceMapper {
    private InstancePersistenceMapper() {}

    static VirtualWorkspaceInstanceEntity toEntity(VirtualWorkspaceInstance instance) {
        Instant provisionedAt = instance.hasProvisionedAt() ? instance.provisionedAt() : null;
        Instant removedAt = instance.hasRemovedAt() ? instance.removedAt() : null;
        return new VirtualWorkspaceInstanceEntity(
                instance.id().value(),
                instance.ownerId().toString(),
                instance.stageId(),
                instance.status(),
                instance.updatedAt(),
                provisionedAt,
                removedAt);
    }

    static VirtualWorkspaceInstance toDomain(VirtualWorkspaceInstanceEntity entity) {
        return VirtualWorkspaceInstance.restore(
                new InstanceId(entity.getId()),
                UUID.fromString(entity.getOwnerId()),
                entity.getStageId(),
                entity.getStatus(),
                entity.getUpdatedAt(),
                entity.getProvisionedAt(),
                entity.getRemovedAt());
    }
}
