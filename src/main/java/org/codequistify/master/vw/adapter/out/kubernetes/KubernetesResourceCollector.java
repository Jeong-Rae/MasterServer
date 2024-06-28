package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KubernetesResourceCollector {
    private final KubernetesResourceClient kubernetesResourceClient;
    private final Logger LOGGER = LoggerFactory.getLogger(KubernetesResourceCollector.class);

    @Scheduled(cron = "0 0 * * * ?")
    public void resourceCollection() {
        List<KubernetesResourceNames> resources =
                kubernetesResourceClient.findResourcesToCleanUpAfterDeadlineExceeded();
        resources.forEach(names -> {
            kubernetesResourceClient.deletePod(names.pod());
            kubernetesResourceClient.deleteService(names.service());
        });

        LOGGER.info("[resourceCollection] Shell {}개 삭제 요청, List: {}", resources.size(), resources);
    }
}
