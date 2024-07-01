package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.List;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.vw.domain.InstanceId;

public interface KubernetesResourceClient {
    void createServiceIfAbsent(InstanceId instanceId);

    void createPodIfAbsent(InstanceId instanceId, StageImageType stageImage);

    void deleteService(String serviceName);

    /**
     * Pod 삭제 요청을 보내고, Pod가 실제로 사라질 때까지 기다리지 않습니다.
     */
    void deletePod(String podName);

    boolean existsService(String serviceName);

    boolean isPodReady(String podName);

    List<KubernetesResourceNames> findResourcesToCleanUpAfterDeadlineExceeded();
}
