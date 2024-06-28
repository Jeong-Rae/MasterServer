package org.codequistify.master.vw.adapter.out.kubernetes;

import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodCondition;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.api.model.PodStatus;
import io.fabric8.kubernetes.api.model.Service;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.KubernetesClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.vw.domain.InstanceId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor
public class Fabric8KubernetesResourceClient implements KubernetesResourceClient {
    private final Logger LOGGER = LoggerFactory.getLogger(Fabric8KubernetesResourceClient.class);

    private final KubernetesPodFactory podFactory;
    private final KubernetesServiceFactory serviceFactory;

    private final KubernetesClient kubernetesClient;

    @Override
    public void createService(InstanceId instanceId) {
        Service service = serviceFactory.create(instanceId);

        service = kubernetesClient
                .services()
                .inNamespace("default")
                .resource(service)
                .create();

        LOGGER.debug(
                "[createServiceOnKubernetes] service: {}", service.getMetadata().getName());
    }

    @Override
    public void createPod(InstanceId instanceId, StageImageType stageImage) {
        Pod pod = podFactory.create(instanceId, stageImage);

        pod = kubernetesClient.pods().inNamespace("default").resource(pod).create();

        LOGGER.debug("[createPodOnKubernetes] pod: {}", pod.getMetadata().getName());
    }

    @Override
    public void deleteService(String svcName) {
        List<StatusDetails> result = kubernetesClient
                .services()
                .inNamespace("default")
                .withName(svcName)
                .delete();

        LOGGER.debug("[deleteAsyncService] result {}", result);
    }

    @Override
    public void deletePod(String podName) {
        List<StatusDetails> result =
                kubernetesClient.pods().inNamespace("default").withName(podName).delete();

        LOGGER.debug("[deleteAsyncPod] result {}", result);
    }

    @Override
    public boolean isPodReady(String podName) {
        Pod pod =
                kubernetesClient.pods().inNamespace("default").withName(podName).get();

        boolean isPodUnavailable = pod == null || pod.getMetadata().getDeletionTimestamp() != null;
        if (isPodUnavailable) {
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

    @Override
    public boolean existsService(String serviceName) {
        return kubernetesClient
                        .services()
                        .inNamespace("default")
                        .withName(serviceName)
                        .get()
                != null;
    }

    @Override
    public boolean existsPod(String podName) {
        return kubernetesClient.pods().inNamespace("default").withName(podName).get() != null;
    }

    @Override
    public List<KubernetesResourceNames> findResourcesToCleanUpAfterDeadlineExceeded() {
        PodList podList = kubernetesClient.pods().inNamespace("default").list();

        return podList.getItems().stream()
                .filter(pod ->
                        KubernetesWorkspaceLabels.isWorkspace(pod.getMetadata().getLabels()))
                .filter(this::isPhaseFailed)
                .filter(this::isReasonDeadlineExceeded)
                .filter(this::hasContainerTerminatedWithError)
                .map(pod -> pod.getMetadata().getLabels().get(KubernetesWorkspaceLabels.INSTANCE_ID))
                .map(InstanceId::new)
                .map(KubernetesResourceNames::forInstance)
                .toList();
    }

    private boolean isPodReadyConditionTrue(PodCondition condition) {
        return "Ready".equals(condition.getType()) && "True".equals(condition.getStatus());
    }

    private boolean isPhaseFailed(Pod pod) {
        return "Failed".equals(pod.getStatus().getPhase());
    }

    private boolean isReasonDeadlineExceeded(Pod pod) {
        return "DeadlineExceeded".equals(pod.getStatus().getReason());
    }

    private boolean hasContainerTerminatedWithError(Pod pod) {
        return pod.getStatus().getContainerStatuses().stream()
                .anyMatch(status -> status.getState().getTerminated() != null
                        && "Error".equals(status.getState().getTerminated().getReason()));
    }
}
