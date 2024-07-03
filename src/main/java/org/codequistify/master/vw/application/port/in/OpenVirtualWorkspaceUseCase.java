package org.codequistify.master.vw.application.port.in;

import java.util.UUID;
import org.codequistify.master.vw.application.instance.OpenVirtualWorkspaceResult;

public interface OpenVirtualWorkspaceUseCase {
    OpenVirtualWorkspaceResult execute(UUID ownerId, long stageId);
}
