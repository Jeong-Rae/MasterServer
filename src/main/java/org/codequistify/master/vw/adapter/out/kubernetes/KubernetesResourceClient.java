package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.List;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.vw.domain.InstanceId;

public interface KubernetesResourceClient {
    void createService(InstanceId instanceId);

    void createPod(InstanceId instanceId, StageImageType stageImage);

    void deleteService(String serviceName);

    /**
     * Pod 삭제 요청을 보내고, Pod가 실제로 사라질 때까지 기다리지 않습니다.
     * 삭제 완료가 필요하면 {@link #existsPod(String)}로 확인합니다.
     */
    void deletePod(String podName);

    boolean existsService(String serviceName);

    boolean existsPod(String podName);

    boolean isPodReady(String podName);

    List<KubernetesResourceNames> findResourcesToCleanUpAfterDeadlineExceeded();
}
