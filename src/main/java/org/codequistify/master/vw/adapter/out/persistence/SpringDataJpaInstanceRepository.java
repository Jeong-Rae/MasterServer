package org.codequistify.master.vw.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.codequistify.master.vw.adapter.out.persistence.VirtualWorkspaceInstanceEntity.Operation;
import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataJpaInstanceRepository extends JpaRepository<VirtualWorkspaceInstanceEntity, String> {
    List<VirtualWorkspaceInstanceEntity> findByOwnerIdAndStageIdAndStatusNotIn(
            long ownerId, long stageId, Collection<InstanceStatus> excludedStatuses);

    @Query(
            """
            SELECT NEW org.codequistify.master.vw.application.port.out.projection.RegisteredInstance(
                instance.id, instance.status, instance.replacedInstanceId)
            FROM VirtualWorkspaceInstanceEntity instance
            WHERE instance.ownerId = :ownerId
                AND instance.stageId = :stageId
                AND instance.operation = :operation
                AND instance.idempotencyKey = :idempotencyKey
            """)
    Optional<RegisteredInstance> findRegistrationByIdempotencyKey(
            @Param("ownerId") long ownerId,
            @Param("stageId") long stageId,
            @Param("operation") Operation operation,
            @Param("idempotencyKey") String idempotencyKey);

    Optional<VirtualWorkspaceInstanceEntity> findByIdAndOwnerId(String id, long ownerId);
}
