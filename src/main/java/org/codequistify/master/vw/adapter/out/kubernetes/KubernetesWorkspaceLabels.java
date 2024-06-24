package org.codequistify.master.vw.adapter.out.kubernetes;

import java.util.Map;
import org.codequistify.master.vw.domain.VirtualWorkspaceName;

final class KubernetesWorkspaceLabels {
    private static final String APP_LABEL = "app";
    private static final String TIER_LABEL = "tire";
    private static final String PLAYER_LABEL = "player";
    private static final String STAGE_LABEL = "stage";

    private static final String APP_NAME = "pol";
    private static final String TERMINAL_TIER = "term";

    private KubernetesWorkspaceLabels() {}

    static Map<String, String> from(VirtualWorkspaceName vwName) {
        return Map.of(
                APP_LABEL, APP_NAME,
                TIER_LABEL, TERMINAL_TIER,
                PLAYER_LABEL, vwName.playerUid(),
                STAGE_LABEL, vwName.stageImageCode());
    }
}
