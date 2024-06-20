package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.vw.application.terminal.TerminalExistence;

public interface GetTerminalExistenceUseCase {
    TerminalExistence execute(String playerUid, Long stageId);
}
