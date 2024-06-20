package org.codequistify.master.vw.application.terminal;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.in.CreateTerminalUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.codequistify.master.vw.application.port.out.TerminalProvisioner;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateTerminal implements CreateTerminalUseCase {
    private final TerminalCreationLock terminalCreationLock;
    private final StageImageCodeLookup stageImageCodeLookup;
    private final TerminalProvisioner terminalProvisioner;

    @Override
    public TerminalAccess execute(Long playerId, String playerUid, Long stageId) {
        TerminalCreationLock.Lease acquiredLock = terminalCreationLock.tryAcquire(playerId, stageId)
                .orElseThrow(TerminalCreationInProgressException::new);

        try (acquiredLock) {
            String stageCode = stageImageCodeLookup.getImageCode(stageId);

            terminalProvisioner.deleteExistingResources(playerUid, stageCode);
            terminalProvisioner.createResources(playerUid, stageCode);
            terminalProvisioner.awaitReadiness(playerUid, stageCode);

            return TerminalAccess.forStage(playerUid, stageCode);
        }
    }
}
