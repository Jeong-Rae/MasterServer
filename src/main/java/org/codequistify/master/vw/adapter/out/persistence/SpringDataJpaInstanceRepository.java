package org.codequistify.master.vw.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataJpaInstanceRepository extends JpaRepository<VirtualWorkspaceInstanceEntity, String> {
    Optional<VirtualWorkspaceInstanceEntity> findByOwnerIdAndStageIdAndStatusNotIn(
            long ownerId, long stageId, Collection<InstanceStatus> excludedStatuses);

    List<VirtualWorkspaceInstanceEntity> findByOwnerIdAndStageIdNotAndStatusNotIn(
            long ownerId, long stageId, Collection<InstanceStatus> excludedStatuses);
}
