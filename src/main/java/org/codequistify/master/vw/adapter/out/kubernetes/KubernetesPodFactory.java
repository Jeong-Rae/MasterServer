package org.codequistify.master.vw.adapter.out.kubernetes;

import io.fabric8.kubernetes.api.model.IntOrString;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodBuilder;
import java.util.Locale;
import org.codequistify.master.domain.stage.domain.StageImageType;
import org.codequistify.master.vw.domain.VirtualWorkspaceName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class KubernetesPodFactory {
    private static final int HTTP_PORT = 8080;

    private final Logger LOGGER = LoggerFactory.getLogger(KubernetesPodFactory.class);
    private static final Long ACTIVE_DEADLINE = 10_800L;

    public Pod create(VirtualWorkspaceName vwName) {
        String stageImageCode = vwName.stageImageCode();
        StageImageType stageImage = StageImageType.valueOf(stageImageCode.toUpperCase(Locale.ROOT));

        return new PodBuilder()
                .withNewMetadata()
                .withName(vwName.value())
                .withLabels(KubernetesWorkspaceLabels.from(vwName))
                .endMetadata()
                .withNewSpec()
                .addNewContainer()
                .withName(stageImageCode)
                .withImage(stageImage.getImageName())
                .addNewPort()
                .withContainerPort(HTTP_PORT)
                .endPort()
                .withNewReadinessProbe() // agent 준비 확인
                .withNewHttpGet()
                .withPath("/health")
                .withPort(new IntOrString(HTTP_PORT))
                .endHttpGet()
                .withInitialDelaySeconds(9)
                .withPeriodSeconds(2)
                .endReadinessProbe()
                .endContainer()
                .withActiveDeadlineSeconds(ACTIVE_DEADLINE)
                .endSpec()
                .build();
    }
}
