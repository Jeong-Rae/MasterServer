package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.access.VirtualWorkspaceUrlResult;

public interface GetOpendVirtualWorkspaceUrlUseCase {
    VirtualWorkspaceUrlResult execute(long ownerId, long stageId);
}
