package org.codequistify.master.vw.application.instance;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.out.InstanceIdGenerator;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.application.shell.ShellAccessResult;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class InstanceProvision {
    private final VirtualWorkspaceProvisioner virtualWorkspaceProvisioner;
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceIdGenerator instanceIdGenerator;

    InstanceRegistrationResult register(
            long ownerId, long stageId, String idempotencyKey, InstanceId replacedInstanceId) {
        Optional<RegisteredInstance> existingRegistration =
                findRegistration(ownerId, stageId, idempotencyKey, replacedInstanceId);
        if (existingRegistration.isPresent()) {
            return InstanceRegistrationResult.replayed(existingRegistration.get());
        }

        VirtualWorkspaceInstance instance = VirtualWorkspaceInstance.beginCreation(
                        instanceIdGenerator.generate(), ownerId, stageId, Instant.now())
                .instance();
        if (!instances.tryAdd(instance, idempotencyKey, replacedInstanceId)) {
            throw new BusinessException(
                    ErrorCode.SHELL_CREATE_FAILED, HttpStatus.CONFLICT, "같은 멱등 키로 다시 요청합니다.");
        }
        return InstanceRegistrationResult.inserted(instance);
    }

    InstanceCreationResult existing(RegisteredInstance instance, String playerUid, String stageCode) {
        ShellAccessResult access = ShellAccessResult.forStage(playerUid, stageCode);
        if (instance.status() == InstanceStatus.ACTIVE) {
            return InstanceCreationResult.ready(instance.instanceId(), access);
        }
        return InstanceCreationResult.accepted(instance.instanceId(), access);
    }

    InstanceCreationResult provision(VirtualWorkspaceInstance instance, String playerUid, String stageCode) {
        InstanceId instanceId = instance.id();
        virtualWorkspaceProvisioner.createResources(instanceId, stageCode);
        virtualWorkspaceProvisioner.awaitReadiness(instanceId);

        instance.confirmReady(Instant.now());
        instances.save(instance);

        return InstanceCreationResult.ready(instanceId, ShellAccessResult.forStage(playerUid, stageCode));
    }

    Optional<RegisteredInstance> findRegistration(
            long ownerId, long stageId, String idempotencyKey, InstanceId replacedInstanceId) {
        return instances
                .findRegistrationByIdempotencyKey(ownerId, stageId, idempotencyKey, replacedInstanceId)
                .map(registered -> {
                    boolean isSameTarget = Objects.equals(registered.replacedInstanceId(), replacedInstanceId);
                    if (!isSameTarget) {
                        throw new BusinessException(
                                ErrorCode.INVALID_HEADER,
                                HttpStatus.UNPROCESSABLE_ENTITY,
                                "다른 인스턴스를 교체하는 데 이미 사용한 멱등 키입니다.");
                    }
                    return registered;
                });
    }
}
