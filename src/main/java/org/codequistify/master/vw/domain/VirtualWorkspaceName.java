package org.codequistify.master.vw.domain;

public record VirtualWorkspaceName(String stageImageCode, String playerUid) {
    public VirtualWorkspaceName {
        stageImageCode = stageImageCode.toLowerCase();
        playerUid = playerUid.toLowerCase();
    }

    public String value() {
        return stageImageCode + "-" + playerUid;
    }
}
