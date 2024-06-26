package org.codequistify.master.vw.adapter.out.persistence;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.domain.stage.repository.StageRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JpaVirtualWorkspaceInstanceRepository implements VirtualWorkspaceInstanceRepository {
    private final SpringDataJpaInstanceRepository instances;
    private final StageRepository stages;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Optional<VirtualWorkspaceInstance> findCurrentByPlayerAndStage(long playerId, long stageId) {
        return instances
                .findByOwnerIdAndStageIdAndStatusNotIn(playerId, stageId, InstanceStatus.endedStatuses())
                .map(InstancePersistenceMapper::toDomain);
    }

    @Override
    public boolean existsCurrentInAnotherStage(long ownerId, long stageId, String stageCode) {
        List<Long> otherStageIds =
                instances
                        .findByOwnerIdAndStageIdNotAndStatusNotIn(ownerId, stageId, InstanceStatus.endedStatuses())
                        .stream()
                        .map(VirtualWorkspaceInstanceEntity::getStageId)
                        .toList();
        return !otherStageIds.isEmpty()
                && stages.existsByIdInAndStageImage(otherStageIds, StageImageType.valueOf(stageCode));
    }

    @Override
    public boolean tryAdd(VirtualWorkspaceInstance instance) {
        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO virtual_workspace_instance (id, owner_id, stage_id, status, updated_at)
                    VALUES (?, ?, ?, ?, ?)
                    """,
                    statement -> {
                        statement.setString(1, instance.id());
                        statement.setLong(2, instance.ownerId());
                        statement.setLong(3, instance.stageId());
                        statement.setString(4, instance.status().name());
                        statement.setTimestamp(
                                5,
                                Timestamp.from(instance.updatedAt()),
                                Calendar.getInstance(TimeZone.getTimeZone("UTC")));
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
