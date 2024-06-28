package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.instance.InstanceCreationResult;

public interface CreateInstanceUseCase {
    InstanceCreationResult execute(Long playerId, String playerUid, Long stageId, String idempotencyKey);
}
