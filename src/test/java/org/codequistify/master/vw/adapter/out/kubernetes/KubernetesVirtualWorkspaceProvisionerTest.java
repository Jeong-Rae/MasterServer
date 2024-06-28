package org.codequistify.master.vw.adapter.out.kubernetes;

import static org.codequistify.master.shared.fixture.InstanceFixture.DEFAULT_INSTANCE_ID;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import org.codequistify.master.domain.stage.domain.StageImageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

@DisplayName("Kubernetes 워크스페이스 리소스 생성")
class KubernetesVirtualWorkspaceProvisionerTest {
    @Test
    void 리소스를_생성하면_Service를_먼저_만들고_Pod를_만듭니다() {
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        KubernetesVirtualWorkspaceProvisioner provisioner =
                new KubernetesVirtualWorkspaceProvisioner(client, new KubernetesInstanceResourceReadiness(client));

        provisioner.createResources(DEFAULT_INSTANCE_ID, "S1001");

        InOrder creationOrder = inOrder(client);
        creationOrder.verify(client).createService(DEFAULT_INSTANCE_ID);
        creationOrder.verify(client).createPod(DEFAULT_INSTANCE_ID, StageImageType.S1001);
    }
}
