package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Kubernetes 인스턴스 리소스 준비 확인")
class KubernetesInstanceResourceReadinessTest {
    @ParameterizedTest(name = "Pod 준비 여부가 {0}이고 Service 존재 여부가 {1}이면 리소스 준비 여부는 {2}입니다")
    @CsvSource({"true, true, true", "true, false, false", "false, true, false", "false, false, false"})
    void 같은_인스턴스의_Pod_준비와_Service_존재_여부로_리소스_준비를_판단합니다(boolean podReady, boolean serviceExists, boolean expectedReady) {
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        given(client.isPodReady("pod-" + DEFAULT_INSTANCE_ID.value())).willReturn(podReady);
        given(client.existsService("svc-" + DEFAULT_INSTANCE_ID.value())).willReturn(serviceExists);
        KubernetesInstanceResourceReadiness readiness = new KubernetesInstanceResourceReadiness(client);

        boolean resourcesReady = readiness.isReady(DEFAULT_INSTANCE_ID);

        assertThat(resourcesReady).isEqualTo(expectedReady);
    }
}
