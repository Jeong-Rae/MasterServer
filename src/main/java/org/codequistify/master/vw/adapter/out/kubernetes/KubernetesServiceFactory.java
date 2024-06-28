package org.codequistify.master.vw.adapter.out.kubernetes;

import io.fabric8.kubernetes.api.model.IntOrString;
import io.fabric8.kubernetes.api.model.Service;
import io.fabric8.kubernetes.api.model.ServiceBuilder;
import java.util.Map;
import org.codequistify.master.vw.domain.InstanceId;
import org.springframework.stereotype.Component;

@Component
public class KubernetesServiceFactory {
    private static final int HTTP_PORT = 8080;
    private static final Long ACTIVE_DEADLINE = 10_800L;

    public Service create(InstanceId instanceId) {
        Map<String, String> workspaceLabels = KubernetesWorkspaceLabels.from(instanceId);

        return new ServiceBuilder()
                .withNewMetadata()
                .withName(KubernetesResourceNames.forInstance(instanceId).service())
                .withLabels(workspaceLabels)
                .endMetadata()
                .withNewSpec()
                .withType("ClusterIP")
                .addNewPort()
                .withName("http")
                .withProtocol("TCP")
                .withPort(HTTP_PORT)
                .withTargetPort(new IntOrString(HTTP_PORT))
                .endPort()
                .withSelector(workspaceLabels)
                .endSpec()
                .build();
    }
}
