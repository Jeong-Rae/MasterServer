package org.codequistify.master.vw.adapter.out.persistence;

import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

final class InstancePersistenceMapper {
    private InstancePersistenceMapper() {}

    static VirtualWorkspaceInstanceEntity toEntity(VirtualWorkspaceInstance instance) {
        return new VirtualWorkspaceInstanceEntity(
                instance.id().value(),
                instance.ownerId(),
                instance.stageId(),
                instance.status(),
                instance.updatedAt(),
                instance.provisionedAt().orElse(null),
                instance.removedAt().orElse(null),
                null,
                null,
                null);
    }

    static VirtualWorkspaceInstance toDomain(VirtualWorkspaceInstanceEntity entity) {
        return VirtualWorkspaceInstance.restore(
                new InstanceId(entity.getId()),
                entity.getOwnerId(),
                entity.getStageId(),
                entity.getStatus(),
                entity.getUpdatedAt(),
                entity.getProvisionedAt(),
                entity.getRemovedAt());
    }
}
