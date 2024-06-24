package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.List;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.springframework.http.HttpStatus;

public class FakeKubernetesResourceClient implements KubernetesResourceClient {
    @Override
    public void createService(StageImageType stageImage, String playerUid) {
        throw new BusinessException(ErrorCode.PSHELL_UNAVAILABLE_LOCALLY, HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    public void createPod(StageImageType stageImage, String playerUid) {
        throw new BusinessException(ErrorCode.PSHELL_UNAVAILABLE_LOCALLY, HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    public void deleteService(String serviceName) {}

    @Override
    public void deletePod(String podName) {}

    @Override
    public boolean existsService(String serviceName) {
        return false;
    }

    @Override
    public boolean existsPod(String podName) {
        return false;
    }

    @Override
    public boolean isPodReady(String podName) {
        return false;
    }

    @Override
    public List<String> findPodNamesToCleanUpAfterDeadlineExceeded() {
        return List.of();
    }
}
