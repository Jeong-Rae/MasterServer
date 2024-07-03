package org.codequistify.master.domain.stage.repository;

import java.util.List;
import java.util.Optional;
import org.codequistify.master.domain.stage.domain.CompletedStage;
import org.codequistify.master.domain.stage.dto.HeatMapDataPoint;
import org.codequistify.master.domain.stage.dto.StageCodeDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CompletedStageRepository extends JpaRepository<CompletedStage, Long> {
    @Query(
            "SELECT NEW org.codequistify.master.domain.stage.dto.StageCodeDTO(c.stage.stageImage, '') "
                    + "FROM CompletedStage c "
                    + "WHERE c.playerId = :playerId AND c.status = org.codequistify.master.domain.stage.domain.CompletedStatus.COMPLETED")
    List<StageCodeDTO> findCompletedStagesByPlayerId(@Param("playerId") byte[] playerId);

    @Query(
            "SELECT NEW org.codequistify.master.domain.stage.dto.StageCodeDTO(c.stage.stageImage, '') "
                    + "FROM CompletedStage c "
                    + "WHERE c.playerId = :playerId AND c.status = org.codequistify.master.domain.stage.domain.CompletedStatus.IN_PROGRESS")
    List<StageCodeDTO> findInProgressStagesByPlayerId(@Param("playerId") byte[] playerId);

    @Query("SELECT NEW org.codequistify.master.domain.stage.dto" + ".HeatMapDataPoint(DATE(cs.modifiedDate), COUNT(*)) "
            + "FROM CompletedStage cs "
            + "WHERE cs.playerId = :playerId "
            + "GROUP BY DATE(cs.modifiedDate)")
    List<HeatMapDataPoint> countDataByModifiedDate(@Param("playerId") byte[] playerId);

    Optional<CompletedStage> findByPlayerIdAndStageId(byte[] playerId, Long stageId);

    boolean existsByPlayerIdAndStageId(byte[] playerId, Long stageId);
}
