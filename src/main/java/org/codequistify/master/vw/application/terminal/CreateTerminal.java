package org.codequistify.master.vw.application.terminal;

import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.vw.application.port.in.CreateTerminalUseCase;
import org.codequistify.master.vw.application.port.out.InstanceIdGenerator;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateTerminal implements CreateTerminalUseCase {
    private static final int MAX_ID_ATTEMPTS = 3;

    private final TerminalCreationLock terminalCreationLock;
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceProvisioner virtualWorkspaceProvisioner;
    private final VirtualWorkspaceLookup virtualWorkspaceLookup;
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceIdGenerator instanceIdGenerator;

    @Override
    public TerminalAccess execute(Long playerId, String playerUid, Long stageId) {
        TerminalCreationLock.Lease acquiredLock = terminalCreationLock
                .tryAcquire(playerId, stageId)
                .orElseThrow(TerminalCreationInProgressException::new);

        try (acquiredLock) {
            String stageCode = stageImageCodeLookup.getImageCode(stageId);
            Optional<VirtualWorkspaceInstance> current = findCurrentInstance(playerId, stageId, stageCode);
            current.ifPresent(instance -> beginRemoval(instance, playerUid, stageCode));

            virtualWorkspaceProvisioner.deleteExistingResources(playerUid, stageCode);
            current.ifPresent(this::confirmRemoval);

            VirtualWorkspaceInstance instance = registerInstance(playerId, stageId);

            virtualWorkspaceProvisioner.createResources(playerUid, stageCode);
            virtualWorkspaceProvisioner.awaitReadiness(playerUid, stageCode);
            instance.confirmReady(Instant.now());
            instances.save(instance);

            return TerminalAccess.forStage(playerUid, stageCode);
        }
    }

    private VirtualWorkspaceInstance registerInstance(long ownerId, long stageId) {
        Instant startedAt = Instant.now();
        for (int attempt = 0; attempt < MAX_ID_ATTEMPTS; attempt++) {
            VirtualWorkspaceInstance instance = VirtualWorkspaceInstance.beginCreation(
                            instanceIdGenerator.generate(), ownerId, stageId, startedAt)
                    .instance();
            if (instances.tryAdd(instance)) {
                return instance;
            }
        }
        throw new IllegalStateException("사용할 수 있는 인스턴스 ID를 발급하지 못했습니다.");
    }

    private Optional<VirtualWorkspaceInstance> findCurrentInstance(long playerId, long stageId, String stageCode) {
        if (instances.existsCurrentInAnotherStage(playerId, stageId, stageCode)) {
            throw new BusinessException(
                    ErrorCode.PSHELL_CREATE_FAILED, HttpStatus.CONFLICT, "같은 스테이지 코드를 사용하는 다른 인스턴스가 이미 있습니다.");
        }

        return instances.findCurrentByPlayerAndStage(playerId, stageId);
    }

    private void beginRemoval(VirtualWorkspaceInstance instance, String playerUid, String stageCode) {
        if (instance.status() == InstanceStatus.REMOVING) {
            return;
        }
        boolean isCreationUnconfirmed =
                instance.status() == InstanceStatus.CREATING && !virtualWorkspaceLookup.exists(playerUid, stageCode);
        if (isCreationUnconfirmed) {
            throw new TerminalCreationInProgressException();
        }

        instance.beginRemoval(Instant.now());
        instances.save(instance);
    }

    private void confirmRemoval(VirtualWorkspaceInstance instance) {
        if (instance.provisionedAt().isPresent()) {
            instance.confirmRemoval(Instant.now());
        } else {
            instance.confirmCreationFailure(Instant.now());
        }
        instances.save(instance);
    }
}
