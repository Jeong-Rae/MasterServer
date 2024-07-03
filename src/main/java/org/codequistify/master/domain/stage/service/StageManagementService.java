package org.codequistify.master.domain.stage.service;

import org.codequistify.master.domain.stage.dto.GradingRequest;
import org.codequistify.master.domain.stage.dto.GradingResponse;
import org.codequistify.master.domain.stage.dto.StageCompletionResponse;
import org.codequistify.master.domain.stage.dto.StageRegistryRequest;
import org.codequistify.master.global.util.SuccessResponse;
import org.codequistify.master.player.domain.PlayerId;

public interface StageManagementService {
    // 스테이지 저장
    void saveStage(StageRegistryRequest request);

    // 문항 채점 요청
    GradingResponse evaluateAnswer(PlayerId playerId, GradingRequest request);

    // 다음 문제 설정 구성
    SuccessResponse composeVirtualWorkspace(PlayerId playerId, GradingRequest request);

    // 풀이 완료 기록
    StageCompletionResponse recordStageComplete(PlayerId playerId, Long stageId);

    // 풀이 시작 기록
    void recordInProgressStageInit(PlayerId playerId, GradingRequest request);

    // 문제 풀이 정보 기록
    public void updateInProgressStage(PlayerId playerId, GradingRequest request);

    // 스테이지 수정
    // 스테이지 문항 수정
    // 스테이지 옵션 수정

}
