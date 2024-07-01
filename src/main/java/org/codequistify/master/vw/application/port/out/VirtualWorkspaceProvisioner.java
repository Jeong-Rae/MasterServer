package org.codequistify.master.vw.application.port.out;

import org.codequistify.master.vw.domain.InstanceId;

public interface VirtualWorkspaceProvisioner {
    void ensureResources(InstanceId instanceId, String stageCode);
}
