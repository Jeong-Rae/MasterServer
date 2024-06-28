package org.codequistify.master.vw.application.port.out;

import org.codequistify.master.vw.domain.InstanceId;

public interface VirtualWorkspaceProvisioner {
    void deleteExistingResources(InstanceId instanceId);

    void createResources(InstanceId instanceId, String stageCode);

    void awaitReadiness(InstanceId instanceId);
}
