package org.codequistify.master.vw.application.port.out;

public interface VirtualWorkspaceProvisioner {
    void deleteExistingResources(String playerUid, String stageCode);

    void createResources(String playerUid, String stageCode);

    void awaitReadiness(String playerUid, String stageCode);
}
