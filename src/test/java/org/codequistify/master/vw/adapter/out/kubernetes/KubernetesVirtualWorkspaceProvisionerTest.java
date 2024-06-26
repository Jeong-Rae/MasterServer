package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.shared.fixture.PlayerFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

@DisplayName("Kubernetes 워크스페이스 리소스 생성")
class KubernetesVirtualWorkspaceProvisionerTest {
    @Test
    void 리소스를_생성하면_Service를_먼저_만들고_Pod를_만듭니다() {
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        KubernetesVirtualWorkspaceProvisioner provisioner = new KubernetesVirtualWorkspaceProvisioner(client);

        provisioner.createResources(PlayerFixture.DEFAULT_UID, "S1001");

        InOrder creationOrder = inOrder(client);
        creationOrder.verify(client).createService(StageImageType.S1001, PlayerFixture.DEFAULT_UID);
        creationOrder.verify(client).createPod(StageImageType.S1001, PlayerFixture.DEFAULT_UID);
    }
}
