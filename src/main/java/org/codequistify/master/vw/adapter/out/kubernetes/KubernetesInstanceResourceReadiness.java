package org.codequistify.master.vw.adapter.out.kubernetes;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.out.InstanceResourceReadiness;
import org.codequistify.master.vw.domain.InstanceId;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KubernetesInstanceResourceReadiness implements InstanceResourceReadiness {
    private final KubernetesResourceClient kubernetesResourceClient;

    @Override
    public boolean isReady(InstanceId instanceId) {
        KubernetesResourceNames names = KubernetesResourceNames.forInstance(instanceId);

        return kubernetesResourceClient.isPodReady(names.pod())
                && kubernetesResourceClient.existsService(names.service());
    }
}
