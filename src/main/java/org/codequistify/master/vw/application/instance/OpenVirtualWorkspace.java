package org.codequistify.master.vw.application.instance;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.in.OpenVirtualWorkspaceUseCase;
import org.codequistify.master.vw.application.port.out.InstanceIdGenerator;
import org.codequistify.master.vw.application.port.out.InstanceResourceReadiness;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

@Service
@RequiredArgsConstructor
public class OpenVirtualWorkspace implements OpenVirtualWorkspaceUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceIdGenerator instanceIdGenerator;
    private final VirtualWorkspaceProvisioner provisioner;
    private final InstanceResourceReadiness resourceReadiness;
    private final InstanceAccessReadiness accessReadiness;
    private final TransactionOperations transactions;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public OpenVirtualWorkspaceResult execute(UUID ownerId, long stageId) {
        String stageCode = stageImageCodeLookup.getImageCode(stageId);
        VirtualWorkspaceInstance instance =
                Objects.requireNonNull(transactions.execute(transaction -> reserveCurrentInstance(ownerId, stageId)));
        if (instance.status() != InstanceStatus.CREATING) {
            return new OpenVirtualWorkspaceResult(accessReadiness.isReady(instance));
        }

        provisioner.ensureResources(instance.id(), stageCode);
        boolean ready = resourceReadiness.isReady(instance.id())
                && Boolean.TRUE.equals(transactions.execute(transaction -> confirmResourceReadiness(instance)));
        return new OpenVirtualWorkspaceResult(ready);
    }

    private VirtualWorkspaceInstance reserveCurrentInstance(UUID ownerId, long stageId) {
        Optional<VirtualWorkspaceInstance> current = instances.findCurrentInstanceForLock(ownerId, stageId);
        if (current.isPresent()) {
            return current.get();
        }

        VirtualWorkspaceInstance instance = VirtualWorkspaceInstance.beginCreation(
                        instanceIdGenerator.generate(), ownerId, stageId, Instant.now())
                .instance();
        if (!instances.registerCurrentInstance(instance)) {
            throw new BusinessException(ErrorCode.INSTANCE_REGISTRATION_FAILED, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return instance;
    }

    private boolean confirmResourceReadiness(VirtualWorkspaceInstance instance) {
        return instances
                .findCurrentInstanceForLock(instance.ownerId(), instance.stageId())
                .filter(current -> current.id().equals(instance.id()))
                .map(current -> {
                    if (current.status() == InstanceStatus.CREATING) {
                        current.confirmReady(Instant.now());
                        instances.save(current);
                    }
                    return current.status() == InstanceStatus.ACTIVE;
                })
                .orElse(false);
    }
}
