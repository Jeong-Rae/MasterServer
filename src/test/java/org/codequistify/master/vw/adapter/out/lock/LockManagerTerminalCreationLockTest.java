package org.codequistify.master.vw.adapter.out.lock;

import org.codequistify.master.global.lock.LockManager;
import org.codequistify.master.vw.application.port.out.TerminalCreationLock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("터미널 생성 잠금")
class LockManagerTerminalCreationLockTest {
    @Test
    void 같은_플레이어와_스테이지에_잠금이_있으면_다른_스레드에서_획득할_수_없습니다() throws Exception {
        TerminalCreationLock lock = new LockManagerTerminalCreationLock(new LockManager());

        try (TerminalCreationLock.Lease lease = lock.tryAcquire(7L, 11L).orElseThrow()) {
            boolean isAcquired = acquireFromAnotherThread(lock).get(5, TimeUnit.SECONDS);

            assertThat(isAcquired).isFalse();
        }
    }

    @Test
    void 잠금을_해제하면_같은_플레이어와_스테이지의_잠금을_다시_획득할_수_있습니다() throws Exception {
        TerminalCreationLock lock = new LockManagerTerminalCreationLock(new LockManager());
        TerminalCreationLock.Lease lease = lock.tryAcquire(7L, 11L).orElseThrow();
        lease.close();

        boolean isAcquired = acquireFromAnotherThread(lock).get(5, TimeUnit.SECONDS);

        assertThat(isAcquired).isTrue();
    }

    private CompletableFuture<Boolean> acquireFromAnotherThread(TerminalCreationLock lock) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<TerminalCreationLock.Lease> lease = lock.tryAcquire(7L, 11L);
            lease.ifPresent(TerminalCreationLock.Lease::close);
            return lease.isPresent();
        });
    }
}
