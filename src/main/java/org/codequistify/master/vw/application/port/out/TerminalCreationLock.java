package org.codequistify.master.vw.application.port.out;

import java.util.Optional;

public interface TerminalCreationLock {
    Optional<Lease> tryAcquire(Long playerId, Long stageId);

    interface Lease extends AutoCloseable {
        @Override
        void close();
    }
}
