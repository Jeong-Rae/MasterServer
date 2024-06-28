package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.shell.ShellAccessResult;

public interface GetStageShellAccessUrlUseCase {
    ShellAccessResult execute(Player player, Long stageId);
}
