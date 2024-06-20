package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.terminal.TerminalAccess;

public interface CreateTerminalUseCase {
    TerminalAccess execute(Long playerId, String playerUid, Long stageId);
}
