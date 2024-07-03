package org.codequistify.master.vw.adapter.out.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InstanceRepositoryAdapter implements VirtualWorkspaceInstanceRepository {
    private final SpringDataJpaInstanceRepository instances;
    private final SpringDataJpaCurrentInstanceRepository currentInstances;
    private final JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<VirtualWorkspaceInstance> findCurrentInstance(UUID ownerId, long stageId) {
        return currentInstances
                .findCurrentInstance(ownerId.toString(), stageId)
                .map(InstancePersistenceMapper::toDomain);
    }

    @Override
    public Optional<VirtualWorkspaceInstance> findCurrentInstanceForLock(UUID ownerId, long stageId) {
        currentInstances.upsert(ownerId.toString(), stageId);
        return findCurrentInstance(ownerId, stageId);
    }

    @Override
    public boolean registerCurrentInstance(VirtualWorkspaceInstance instance) {
        String instanceId = instance.id().value();
        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO virtual_workspace_instance (id, owner_id, stage_id, status, updated_at)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    statement -> {
                        statement.setString(1, instanceId);
                        statement.setString(2, instance.ownerId().toString());
                        statement.setLong(3, instance.stageId());
                        statement.setString(4, instance.status().name());
                        statement.setTimestamp(
                                5,
                                Timestamp.from(instance.updatedAt()),
                                Calendar.getInstance(TimeZone.getTimeZone("UTC")));
                    });
        } catch (DuplicateKeyException exception) {
            return false;
        }

        VirtualWorkspaceInstanceEntity reference =
                entityManager.getReference(VirtualWorkspaceInstanceEntity.class, instanceId);
        if (currentInstances.updateCurrentInstanceIfAbsent(instance.ownerId().toString(), instance.stageId(), reference)
                != 1) {
            throw new IllegalStateException("VW에 인스턴스를 배정할 수 없습니다.");
        }
        return true;
    }

    @Override
    public void save(VirtualWorkspaceInstance instance) {
        instances.save(InstancePersistenceMapper.toEntity(instance));
    }
}
