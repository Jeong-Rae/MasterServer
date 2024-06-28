package org.codequistify.master.vw.adapter.out.persistence;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.adapter.out.persistence.VirtualWorkspaceInstanceEntity.Operation;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InstanceRepositoryAdapter implements VirtualWorkspaceInstanceRepository {
    private final SpringDataJpaInstanceRepository instances;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<VirtualWorkspaceInstance> findConnectionCandidatesByOwnerAndStage(long ownerId, long stageId) {
        return instances
                .findByOwnerIdAndStageIdAndStatusNotIn(ownerId, stageId, InstanceStatus.endedStatuses())
                .stream()
                .map(InstancePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<RegisteredInstance> findRegistrationByIdempotencyKey(
            long ownerId, long stageId, String idempotencyKey, InstanceId replacedInstanceId) {
        Operation operation = Operation.fromReplacement(replacedInstanceId);
        return instances.findRegistrationByIdempotencyKey(ownerId, stageId, operation, idempotencyKey);
    }

    @Override
    public Optional<VirtualWorkspaceInstance> findByIdAndOwner(InstanceId instanceId, long ownerId) {
        return instances.findByIdAndOwnerId(instanceId.value(), ownerId).map(InstancePersistenceMapper::toDomain);
    }

    @Override
    public boolean tryAdd(VirtualWorkspaceInstance instance, String idempotencyKey, InstanceId replacedInstanceId) {
        Operation operation = Operation.fromReplacement(replacedInstanceId);

        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO virtual_workspace_instance
                        (id, owner_id, stage_id, status, updated_at, operation, idempotency_key, replaced_instance_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    statement -> {
                        statement.setString(1, instance.id().value());
                        statement.setLong(2, instance.ownerId());
                        statement.setLong(3, instance.stageId());
                        statement.setString(4, instance.status().name());
                        statement.setTimestamp(
                                5,
                                Timestamp.from(instance.updatedAt()),
                                Calendar.getInstance(TimeZone.getTimeZone("UTC")));
                        statement.setString(6, operation.name());
                        statement.setString(7, idempotencyKey);
                        statement.setString(8, replacedInstanceId == null ? null : replacedInstanceId.value());
                    });
            return true;
        } catch (DuplicateKeyException exception) {
            return false;
        }
    }

    @Override
    public void save(VirtualWorkspaceInstance instance) {
        instances.save(InstancePersistenceMapper.toEntity(instance));
    }
}
