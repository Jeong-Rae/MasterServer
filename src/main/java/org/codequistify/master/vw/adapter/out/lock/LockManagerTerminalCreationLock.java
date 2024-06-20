package org.codequistify.master.vw.adapter.out.lock;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.lock.LockManager;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LockManagerTerminalCreationLock implements TerminalCreationLock {
    private final LockManager lockManager;

    @Override
    public Optional<Lease> tryAcquire(Long playerId, Long stageId) {
        synchronized (lockManager) {
            boolean isAcquired = lockManager.getLock(playerId, stageId).tryLock();
            if (!isAcquired) {
                return Optional.empty();
            }
        }

        return Optional.of(() -> release(playerId, stageId));
    }

    private void release(Long playerId, Long stageId) {
        synchronized (lockManager) {
            lockManager.unlock(playerId, stageId);
        }
    }
}
