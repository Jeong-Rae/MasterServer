package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.Map;
import org.codequistify.master.vw.domain.InstanceId;

final class KubernetesWorkspaceLabels {
    private static final String APP_LABEL = "app";
    private static final String TIER_LABEL = "tier";
    static final String INSTANCE_ID = "vw-instance-id";

    private static final String APP_NAME = "pol";
    private static final String INSTANCE_TIER = "instance";

    private KubernetesWorkspaceLabels() {}

    static Map<String, String> from(InstanceId instanceId) {
        return Map.of(
                APP_LABEL, APP_NAME,
                TIER_LABEL, INSTANCE_TIER,
                INSTANCE_ID, instanceId.value());
    }

    static boolean isWorkspace(Map<String, String> labels) {
        return labels != null
                && APP_NAME.equals(labels.get(APP_LABEL))
                && INSTANCE_TIER.equals(labels.get(TIER_LABEL))
                && labels.get(INSTANCE_ID) != null
                && !labels.get(INSTANCE_ID).isBlank();
    }
}
