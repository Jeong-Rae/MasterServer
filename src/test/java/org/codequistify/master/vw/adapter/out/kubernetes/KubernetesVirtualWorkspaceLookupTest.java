package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import org.codequistify.master.shared.fixture.PlayerFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Kubernetes 워크스페이스 존재 확인")
class KubernetesVirtualWorkspaceLookupTest {
    @ParameterizedTest(name = "Pod가 {0}이고 Service가 {1}이면 워크스페이스 존재 여부는 {2}입니다")
    @CsvSource({"true, true, true", "true, false, false", "false, true, false", "false, false, false"})
    void 워크스페이스_이름으로_조회한_Pod와_Service가_모두_있어야_워크스페이스가_존재합니다(
            boolean podExists, boolean serviceExists, boolean expectedExists) {
        String resourceName = "s1001-pol-bddz1t-uubyomamtt";
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        given(client.existsPod(resourceName)).willReturn(podExists);
        given(client.existsService(resourceName)).willReturn(serviceExists);
        KubernetesVirtualWorkspaceLookup lookup = new KubernetesVirtualWorkspaceLookup(client);

        boolean workspaceExists = lookup.exists(PlayerFixture.DEFAULT_UID, "S1001");

        assertThat(workspaceExists).isEqualTo(expectedExists);
    }

    @Test
    void 로컬_Fake로_조회하면_워크스페이스가_없다고_반환합니다() {
        KubernetesVirtualWorkspaceLookup lookup =
                new KubernetesVirtualWorkspaceLookup(new FakeKubernetesResourceClient());

        boolean workspaceExists = lookup.exists(PlayerFixture.DEFAULT_UID, "S1001");

        assertThat(workspaceExists).isFalse();
    }
}
