package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.instance.InstanceCreationResult;
import org.codequistify.master.vw.domain.InstanceId;

public interface RecreateInstanceUseCase {
    InstanceCreationResult execute(Long playerId, String playerUid, InstanceId instanceId, String idempotencyKey);
}
