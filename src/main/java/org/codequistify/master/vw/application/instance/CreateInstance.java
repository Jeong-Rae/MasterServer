package org.codequistify.master.vw.application.instance;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.in.CreateInstanceUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateInstance implements CreateInstanceUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;
    private final InstanceProvision instanceProvision;

    @Override
    @Transactional
    public InstanceCreationResult execute(Long playerId, String playerUid, Long stageId, String idempotencyKey) {
        String stageCode = stageImageCodeLookup.getImageCode(stageId);

        InstanceRegistrationResult registration = instanceProvision.register(playerId, stageId, idempotencyKey, null);
        if (!registration.isNew()) {
            return instanceProvision.existing(registration.existing(), playerUid, stageCode);
        }
        return instanceProvision.provision(registration.instance(), playerUid, stageCode);
    }
}
