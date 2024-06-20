package org.codequistify.master.vw.application.terminal;

public record TerminalExistence(
        String uid,
        Long stageId,
        String stageCode,
        boolean exists
) {
}
