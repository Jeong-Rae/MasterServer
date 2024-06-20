package org.codequistify.master.domain.lab.client;

import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodCondition;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.api.model.PodStatus;
import io.fabric8.kubernetes.api.model.Service;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.lab.factory.PodFactory;
import org.codequistify.master.domain.lab.factory.ServiceFactory;
import org.codequistify.master.domain.lab.utils.KubernetesResourceNaming;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RequiredArgsConstructor
public class Fabric8KubernetesResourceClient implements KubernetesResourceClient {
    private final Logger LOGGER = LoggerFactory.getLogger(Fabric8KubernetesResourceClient.class);

    private final PodFactory podFactory;
    private final ServiceFactory serviceFactory;

    private final KubernetesClient kubernetesClient;

    @Override
    public void createService(StageImageType stageImage, String playerUid) {
        Service service = serviceFactory.create(stageImage, 8080, playerUid.toLowerCase());

        service = kubernetesClient.services()
                .inNamespace("default")
                .resource(service)
                .create();

        LOGGER.debug("[createServiceOnKubernetes] service: {}", service.getMetadata().getName());
    }

    @Override
    public void createPod(StageImageType stageImage, String playerUid) {
        Pod pod = podFactory.create(stageImage, 8080, playerUid.toLowerCase());

        pod = kubernetesClient.pods()
                .inNamespace("default")
                .resource(pod)
                .create();

        LOGGER.debug("[createPodOnKubernetes] pod: {}", pod.getMetadata().getName());
    }

    @Override
    public void deleteService(String svcName) {
        List<StatusDetails> result = kubernetesClient.services()
                .inNamespace("default")
                .withName(svcName)
                .delete();

        LOGGER.debug("[deleteAsyncService] result {}", result);
    }

    @Override
    public void deletePod(String podName) {
        List<StatusDetails> result = kubernetesClient.pods()
                .inNamespace("default")
                .withName(podName)
                .delete();

        LOGGER.debug("[deleteAsyncPod] result {}", result);
    }

    public Service getService(Stage stage, Player player) {
        String svcName = KubernetesResourceNaming.getServiceName(stage.getStageImage().name(), player.getUid());

        Service service = kubernetesClient.services()
                .inNamespace("default")
                .withName(svcName)
                .get();

        LOGGER.debug("[getService] name : {}", service.getMetadata().getName());
        return service;
    }

    @Override
    public boolean isPodReady(String podName) {
        Pod pod = kubernetesClient.pods()
                .inNamespace("default")
                .withName(podName)
                .get();

        if (pod == null) {
            return false;
        }

        PodStatus status = pod.getStatus();
        if (status == null) {
            return false;
        }

        List<PodCondition> conditions = status.getConditions();
        if (conditions == null) {
            return false;
        }

        LOGGER.debug("[getPod] name : {}", pod.getMetadata().getName());
        return conditions.stream().anyMatch(this::isPodReadyConditionTrue);
    }

    private boolean isPodReadyConditionTrue(PodCondition condition) {
        return "Ready".equals(condition.getType()) && "True".equals(condition.getStatus());
    }

    @Override
    public boolean existsService(String serviceName) {
        return kubernetesClient.services()
                .inNamespace("default")
                .withName(serviceName)
                .get() != null;
    }

    @Override
    public boolean existsPod(String podName) {
        return kubernetesClient.pods()
                .inNamespace("default")
                .withName(podName)
                .get() != null;
    }

    @Override
    public List<String> findPodNamesToCleanUpAfterDeadlineExceeded() {
        PodList podList = kubernetesClient.pods().inNamespace("default").list();

        return podList.getItems().stream()
                .filter(this::isPhaseFailed)
                .filter(this::isReasonDeadlineExceeded)
                .filter(this::hasContainerTerminatedWithError)
                .map(pod -> pod.getMetadata().getName())
                .toList();
    }

    private boolean isPhaseFailed(Pod pod) {
        return "Failed".equals(pod.getStatus().getPhase());
    }

    private boolean isReasonDeadlineExceeded(Pod pod) {
        return "DeadlineExceeded".equals(pod.getStatus().getReason());
    }

    private boolean hasContainerTerminatedWithError(Pod pod) {
        return pod.getStatus().getContainerStatuses().stream()
                .anyMatch(status -> status.getState().getTerminated() != null &&
                        "Error".equals(status.getState().getTerminated().getReason()));
    }

}
