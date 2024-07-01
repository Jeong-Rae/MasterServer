package org.codequistify.master.vw.domain;

import java.util.Set;

public enum InstanceStatus {
    CREATING,
    ACTIVE,
    REMOVING,
    REMOVED,
    CREATION_FAILED;

    private static final Set<InstanceStatus> ENDED_STATUSES = Set.of(REMOVED, CREATION_FAILED);

    public boolean hasEnded() {
        return ENDED_STATUSES.contains(this);
    }
}
