package org.codequistify.master.vw.application.port.in;

import java.util.UUID;
import org.codequistify.master.vw.application.access.VirtualWorkspaceUrlResult;

public interface GetOpendVirtualWorkspaceUrlUseCase {
    VirtualWorkspaceUrlResult execute(UUID ownerId, long stageId);
}
