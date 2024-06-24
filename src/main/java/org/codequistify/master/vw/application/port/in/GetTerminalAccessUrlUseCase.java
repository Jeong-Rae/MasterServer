package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.terminal.TerminalAccess;

public interface GetTerminalAccessUrlUseCase {
    TerminalAccess execute(Player player, Long stageId);
}
