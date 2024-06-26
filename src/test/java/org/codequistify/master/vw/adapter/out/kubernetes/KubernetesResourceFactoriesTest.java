package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;

import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.Service;
import java.util.Map;
import org.codequistify.master.shared.fixture.PlayerFixture;
import org.codequistify.master.vw.domain.VirtualWorkspaceName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Kubernetes 리소스 팩토리")
class KubernetesResourceFactoriesTest {
    @Test
    void 워크스페이스_이름으로_Pod를_생성합니다() {
        VirtualWorkspaceName vwName = new VirtualWorkspaceName("S0000", PlayerFixture.DEFAULT_UID);
        String expectedPlayerLabel = PlayerFixture.DEFAULT_UID.toLowerCase();
        String stageLabel = "s0000";
        String expectedResourceName = stageLabel + "-" + expectedPlayerLabel;
        int expectedPort = 8080;
        Map<String, String> expectedLabels =
                Map.of("app", "pol", "tire", "term", "player", expectedPlayerLabel, "stage", stageLabel);

        Pod pod = new KubernetesPodFactory().create(vwName);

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
        assertThat(actualContainerName).isEqualTo(stageLabel);
        assertThat(actualImageName).isEqualTo("polhub/s1001:latest");
        assertThat(actualContainerPort).isEqualTo(expectedPort);
        assertThat(actualReadinessPort).isEqualTo(expectedPort);
    }

    @Test
    void 워크스페이스_이름으로_Service를_생성합니다() {
        VirtualWorkspaceName vwName = new VirtualWorkspaceName("S0000", PlayerFixture.DEFAULT_UID);
        String expectedPlayerLabel = PlayerFixture.DEFAULT_UID.toLowerCase();
        String stageLabel = "s0000";
        String expectedResourceName = stageLabel + "-" + expectedPlayerLabel;
        int expectedPort = 8080;
        Map<String, String> expectedLabels =
                Map.of("app", "pol", "tire", "term", "player", expectedPlayerLabel, "stage", stageLabel);
        Service service = new KubernetesServiceFactory().create(vwName);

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
