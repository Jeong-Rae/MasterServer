package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.instance.OpenVirtualWorkspaceResult;

public interface OpenVirtualWorkspaceUseCase {
    OpenVirtualWorkspaceResult execute(long ownerId, long stageId);
}
