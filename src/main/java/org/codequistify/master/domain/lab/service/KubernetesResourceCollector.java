package org.codequistify.master.domain.lab.service;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KubernetesResourceCollector {
    private final KubernetesResourceClient kubernetesResourceClient;
    private final Logger LOGGER = LoggerFactory.getLogger(KubernetesResourceCollector.class);

    @Scheduled(cron = "0 0 * * * ?")
    public void resourceCollection() {
        List<String> podNamesToCleanUp = kubernetesResourceClient.findPodNamesToCleanUpAfterDeadlineExceeded();
        podNamesToCleanUp.forEach(podName -> {
            kubernetesResourceClient.deletePod(podName);
            kubernetesResourceClient.deleteService(podName);
        });

        LOGGER.info("[resourceCollection] PShell {}개 삭제 요청, List: {}", podNamesToCleanUp.size(), podNamesToCleanUp);
    }

}
