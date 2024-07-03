package org.codequistify.master.vw.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

interface SpringDataJpaCurrentInstanceRepository extends Repository<CurrentInstanceEntity, CurrentInstanceEntity.Key> {
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(
            value =
                    """
                    INSERT INTO virtual_workspace (owner_id, stage_id)
                    VALUES (:ownerId, :stageId)
                    ON DUPLICATE KEY UPDATE owner_id = virtual_workspace.owner_id
                    """,
            nativeQuery = true)
    void upsert(@Param("ownerId") String ownerId, @Param("stageId") long stageId);

    @Query(
            """
            SELECT i
            FROM CurrentInstanceEntity assignment
            JOIN assignment.currentInstance i
            WHERE assignment.ownerId = :ownerId AND assignment.stageId = :stageId
                AND i.ownerId = assignment.ownerId AND i.stageId = assignment.stageId
            """)
    Optional<VirtualWorkspaceInstanceEntity> findCurrentInstance(
            @Param("ownerId") String ownerId, @Param("stageId") long stageId);

    @Modifying
    @Query(
            """
            UPDATE CurrentInstanceEntity assignment
            SET assignment.currentInstance = :instance
            WHERE assignment.ownerId = :ownerId AND assignment.stageId = :stageId
                AND assignment.currentInstance IS NULL
            """)
    int updateCurrentInstanceIfAbsent(
            @Param("ownerId") String ownerId,
            @Param("stageId") long stageId,
            @Param("instance") VirtualWorkspaceInstanceEntity instance);
}
