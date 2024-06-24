package org.codequistify.master.vw.adapter.out.kubernetes;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceLookup;
import org.codequistify.master.vw.domain.VirtualWorkspaceName;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KubernetesVirtualWorkspaceLookup implements VirtualWorkspaceLookup {
    private final KubernetesResourceClient kubernetesResourceClient;

    @Override
    public boolean exists(String playerUid, String stageCode) {
        String resourceName = new VirtualWorkspaceName(stageCode, playerUid).value();

        boolean podExists = kubernetesResourceClient.existsPod(resourceName);
        boolean serviceExists = kubernetesResourceClient.existsService(resourceName);

        return podExists && serviceExists;
    }
}
