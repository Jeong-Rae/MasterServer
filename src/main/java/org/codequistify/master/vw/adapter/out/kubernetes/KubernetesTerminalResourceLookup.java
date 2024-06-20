package org.codequistify.master.vw.adapter.out.kubernetes;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.codequistify.master.domain.lab.utils.KubernetesResourceNaming;
import org.codequistify.master.vw.application.port.out.TerminalResourceLookup;
import org.codequistify.master.vw.domain.terminal.TerminalResourcePresence;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KubernetesTerminalResourceLookup implements TerminalResourceLookup {
    private final KubernetesResourceClient kubernetesResourceClient;

    @Override
    public TerminalResourcePresence findPresence(String playerUid, String stageCode) {
        String podName = KubernetesResourceNaming.getPodName(stageCode, playerUid);
        String serviceName = KubernetesResourceNaming.getServiceName(stageCode, playerUid);

        boolean podExists = kubernetesResourceClient.existsPod(podName);
        boolean serviceExists = kubernetesResourceClient.existsService(serviceName);

        return new TerminalResourcePresence(podExists, serviceExists);
    }
}
