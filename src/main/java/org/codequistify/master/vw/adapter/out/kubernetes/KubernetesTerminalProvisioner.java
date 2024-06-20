package org.codequistify.master.vw.adapter.out.kubernetes;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.codequistify.master.domain.lab.utils.KubernetesResourceNaming;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.TerminalProvisioner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KubernetesTerminalProvisioner implements TerminalProvisioner {
    private final KubernetesResourceClient kubernetesResourceClient;
    private final Logger LOGGER = LoggerFactory.getLogger(KubernetesTerminalProvisioner.class);
    private static final int MAX_DELETION_CONFIRMATION_RETRIES = 20;
    private static final long DELETION_CONFIRMATION_INTERVAL_MILLIS = 5000L;
    private static final int MAX_POD_READINESS_RETRIES = 21;
    private static final long POD_READINESS_RETRY_INTERVAL_MILLIS = 2000L;

    @Override
    @LogExecutionTime
    public void createResources(String playerUid, String stageCode) {
        StageImageType stageImage = StageImageType.valueOf(stageCode);
        kubernetesResourceClient.createService(stageImage, playerUid);
        kubernetesResourceClient.createPod(stageImage, playerUid);
    }

    @Override
    @LogExecutionTime
    public void deleteExistingResources(String playerUid, String stageCode) {
        String podName = KubernetesResourceNaming.getPodName(stageCode, playerUid);
        String serviceName = KubernetesResourceNaming.getServiceName(stageCode, playerUid);

        kubernetesResourceClient.deletePod(podName);
        kubernetesResourceClient.deleteService(serviceName);

        boolean isPodDeletionConfirmed = false;
        boolean isServiceDeletionConfirmed = false;
        int retryCount = 0;

        while (!isPodDeletionConfirmed || !isServiceDeletionConfirmed) {
            boolean hasJustConfirmedPodDeletion =
                    !isPodDeletionConfirmed && !kubernetesResourceClient.existsPod(podName);
            if (hasJustConfirmedPodDeletion) {
                isPodDeletionConfirmed = true;
                LOGGER.info("[deleteExistingResources] Pod 삭제 확인 {}번 시도", retryCount);
            }
            boolean hasJustConfirmedServiceDeletion =
                    !isServiceDeletionConfirmed && !kubernetesResourceClient.existsService(serviceName);
            if (hasJustConfirmedServiceDeletion) {
                isServiceDeletionConfirmed = true;
                LOGGER.info("[deleteExistingResources] Service 삭제 확인 {}번 시도", retryCount);
            }
            boolean hasExceededRetryLimit = retryCount > MAX_DELETION_CONFIRMATION_RETRIES;
            if (hasExceededRetryLimit) {
                LOGGER.error("[deleteExistingResources] {}", ErrorCode.PSHELL_CREATE_FAILED.getMessage());
                throw new BusinessException(ErrorCode.PSHELL_CREATE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            try {
                Thread.sleep(DELETION_CONFIRMATION_INTERVAL_MILLIS);
                retryCount++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                LOGGER.info("[deleteExistingResources] 인터럽트 오류 발생");
                throw new BusinessException(ErrorCode.FAIL_PROCEED, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
    }

    @Override
    @LogExecutionTime
    public void awaitReadiness(String playerUid, String stageCode) {
        String podName = KubernetesResourceNaming.getPodName(stageCode, playerUid);

        for (int retryCount = 0; retryCount <= MAX_POD_READINESS_RETRIES; retryCount++) {
            boolean isRetry = retryCount > 0;
            if (isRetry) {
                try {
                    Thread.sleep(POD_READINESS_RETRY_INTERVAL_MILLIS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    LOGGER.info("[checkPodReady] 인터럽트 오류 발생");
                    throw new BusinessException(ErrorCode.FAIL_PROCEED, HttpStatus.INTERNAL_SERVER_ERROR);
                }
            }

            boolean isPodReady = kubernetesResourceClient.isPodReady(podName);
            if (isPodReady) {
                LOGGER.info("[awaitReadiness] 네트워크 구성완료, time: {}ms",
                        retryCount * POD_READINESS_RETRY_INTERVAL_MILLIS);
                return;
            }
        }

        LOGGER.error("[checkPodReady] {}", ErrorCode.PSHELL_CREATE_FAILED.getMessage());
        throw new BusinessException(ErrorCode.PSHELL_CREATE_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
