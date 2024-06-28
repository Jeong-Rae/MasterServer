package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;

import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.Service;
import java.util.Map;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Kubernetes 리소스 팩토리")
class KubernetesResourceFactoriesTest {
    @Test
    void 인스턴스_ID로_Pod_이름과_라벨을_지정합니다() {
        String expectedResourceName = "pod-" + DEFAULT_INSTANCE_ID.value();
        int expectedPort = 8080;
        Map<String, String> expectedLabels =
                Map.of("app", "pol", "tier", "instance", "vw-instance-id", DEFAULT_INSTANCE_ID.value());

        Pod pod = new KubernetesPodFactory().create(DEFAULT_INSTANCE_ID, StageImageType.S0000);

        String actualResourceName = pod.getMetadata().getName();
        Map<String, String> actualLabels = pod.getMetadata().getLabels();
        var container = pod.getSpec().getContainers().get(0);
        String actualContainerName = container.getName();
        String actualImageName = container.getImage();
        int actualContainerPort = container.getPorts().get(0).getContainerPort();
        int actualReadinessPort =
                container.getReadinessProbe().getHttpGet().getPort().getIntVal();

        assertThat(actualResourceName).isEqualTo(expectedResourceName);
        assertThat(actualLabels).containsExactlyInAnyOrderEntriesOf(expectedLabels);
        assertThat(actualContainerName).isEqualTo("s0000");
        assertThat(actualImageName).isEqualTo("polhub/s1001:latest");
        assertThat(actualContainerPort).isEqualTo(expectedPort);
        assertThat(actualReadinessPort).isEqualTo(expectedPort);
    }

    @Test
    void 인스턴스_ID로_Service_이름과_Pod_셀렉터를_지정합니다() {
        String expectedResourceName = "svc-" + DEFAULT_INSTANCE_ID.value();
        int expectedPort = 8080;
        Map<String, String> expectedLabels =
                Map.of("app", "pol", "tier", "instance", "vw-instance-id", DEFAULT_INSTANCE_ID.value());

        Service service = new KubernetesServiceFactory().create(DEFAULT_INSTANCE_ID);

        String actualResourceName = service.getMetadata().getName();
        Map<String, String> actualLabels = service.getMetadata().getLabels();
        Map<String, String> actualSelector = service.getSpec().getSelector();
        String actualType = service.getSpec().getType();
        var servicePort = service.getSpec().getPorts().get(0);
        String actualPortName = servicePort.getName();
        String actualPortProtocol = servicePort.getProtocol();
        int actualPort = servicePort.getPort();
        int actualTargetPort = servicePort.getTargetPort().getIntVal();

        assertThat(actualResourceName).isEqualTo(expectedResourceName);
        assertThat(actualLabels).containsExactlyInAnyOrderEntriesOf(expectedLabels);
        assertThat(actualSelector).containsExactlyInAnyOrderEntriesOf(expectedLabels);
        assertThat(actualType).isEqualTo("ClusterIP");
        assertThat(actualPortName).isEqualTo("http");
        assertThat(actualPortProtocol).isEqualTo("TCP");
        assertThat(actualPort).isEqualTo(expectedPort);
        assertThat(actualTargetPort).isEqualTo(expectedPort);
    }
}
