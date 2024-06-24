package org.codequistify.master.vw.application.terminal;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.in.CreateTerminalUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceProvisioner;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateTerminal implements CreateTerminalUseCase {
    private final TerminalCreationLock terminalCreationLock;
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceProvisioner virtualWorkspaceProvisioner;

    @Override
    public TerminalAccess execute(Long playerId, String playerUid, Long stageId) {
        TerminalCreationLock.Lease acquiredLock = terminalCreationLock
                .tryAcquire(playerId, stageId)
                .orElseThrow(TerminalCreationInProgressException::new);

        try (acquiredLock) {
            String stageCode = stageImageCodeLookup.getImageCode(stageId);

            virtualWorkspaceProvisioner.deleteExistingResources(playerUid, stageCode);
            virtualWorkspaceProvisioner.createResources(playerUid, stageCode);
            virtualWorkspaceProvisioner.awaitReadiness(playerUid, stageCode);

            return TerminalAccess.forStage(playerUid, stageCode);
        }
    }
}
