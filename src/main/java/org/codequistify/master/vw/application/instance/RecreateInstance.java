package org.codequistify.master.vw.application.instance;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.in.RecreateInstanceUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecreateInstance implements RecreateInstanceUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceProvisioner virtualWorkspaceProvisioner;
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceProvision instanceProvision;

    @Override
    @Transactional
    public InstanceCreationResult execute(
            Long playerId, String playerUid, InstanceId instanceId, String idempotencyKey) {
        VirtualWorkspaceInstance target = instances
                .findByIdAndOwner(instanceId, playerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHELL_NOT_FOUND, HttpStatus.NOT_FOUND));

        long stageId = target.stageId();
        String stageCode = stageImageCodeLookup.getImageCode(stageId);
        InstanceId replacedInstanceId = target.id();

        if (target.status() != InstanceStatus.ACTIVE) {
            RegisteredInstance replacement = instanceProvision
                    .findRegistration(playerId, stageId, idempotencyKey, replacedInstanceId)
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.SHELL_CREATE_FAILED, HttpStatus.CONFLICT, "활성 인스턴스만 교체할 수 있습니다."));
            InstanceCreationResult result = instanceProvision.existing(replacement, playerUid, stageCode);
            return result;
        }

        InstanceRegistrationResult registration =
                instanceProvision.register(playerId, stageId, idempotencyKey, replacedInstanceId);
        if (!registration.isNew()) {
            return instanceProvision.existing(registration.existing(), playerUid, stageCode);
        }

        target.beginRemoval(Instant.now());
        instances.save(target);

        virtualWorkspaceProvisioner.deleteExistingResources(replacedInstanceId);

        target.confirmRemoval(Instant.now());
        instances.save(target);

        return instanceProvision.provision(registration.instance(), playerUid, stageCode);
    }
}
