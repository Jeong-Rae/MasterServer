package org.codequistify.master.vw.application.terminal;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.in.GetTerminalExistenceUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceLookup;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTerminalExistence implements GetTerminalExistenceUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceLookup virtualWorkspaceLookup;

    @Override
    public TerminalExistence execute(String playerUid, Long stageId) {
        String stageCode = stageImageCodeLookup.getImageCode(stageId);

        boolean workspaceExists = virtualWorkspaceLookup.exists(playerUid, stageCode);

        return new TerminalExistence(playerUid, stageId, stageCode, workspaceExists);
    }
}
