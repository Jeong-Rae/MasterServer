package org.codequistify.master.vw.adapter.out.kubernetes;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.codequistify.master.vw.domain.InstanceId;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KubernetesVirtualWorkspaceProvisioner implements VirtualWorkspaceProvisioner {
    private final KubernetesResourceClient kubernetesResourceClient;

    @Override
    @LogExecutionTime
    public void ensureResources(InstanceId instanceId, String stageCode) {
        StageImageType stageImage = StageImageType.valueOf(stageCode);
        kubernetesResourceClient.createServiceIfAbsent(instanceId);
        kubernetesResourceClient.createPodIfAbsent(instanceId, stageImage);
    }
}
