package org.codequistify.master.vw.application.port.out;

import org.codequistify.master.vw.domain.terminal.TerminalResourcePresence;

public interface TerminalResourceLookup {
    TerminalResourcePresence findPresence(String playerUid, String stageCode);
}
