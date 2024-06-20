package org.codequistify.master.vw.domain.terminal;

public record TerminalResourcePresence(boolean podExists, boolean serviceExists) {
    public boolean terminalExists() {
        return podExists && serviceExists;
    }
}
