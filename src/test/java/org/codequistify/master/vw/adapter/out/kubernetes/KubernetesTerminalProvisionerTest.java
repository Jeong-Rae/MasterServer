package org.codequistify.master.vw.adapter.out.kubernetes;

import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

@DisplayName("터미널 리소스 생성")
class KubernetesTerminalProvisionerTest {
    @Test
    void 리소스를_생성하면_Service를_먼저_만들고_Pod를_만듭니다() {
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        KubernetesTerminalProvisioner provisioner = new KubernetesTerminalProvisioner(client);

        provisioner.createResources("Player-ABC", "S1001");

        InOrder creationOrder = inOrder(client);
        creationOrder.verify(client).createService(StageImageType.S1001, "Player-ABC");
        creationOrder.verify(client).createPod(StageImageType.S1001, "Player-ABC");
    }
}
