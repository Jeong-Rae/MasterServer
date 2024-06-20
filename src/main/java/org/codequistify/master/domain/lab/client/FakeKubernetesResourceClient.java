package org.codequistify.master.domain.lab.client;

import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("local & !deploy & !production")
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
    public void deleteService(String serviceName) {
    }

    @Override
    public void deletePod(String podName) {
    }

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
