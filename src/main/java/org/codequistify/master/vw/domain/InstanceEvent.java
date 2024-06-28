package org.codequistify.master.vw.domain;

import java.time.Instant;
import java.util.Objects;

public record InstanceEvent(InstanceId instanceId, Type type, Instant occurredAt) {
    public enum Type {
        CREATION_REQUESTED,
        PROVISIONED,
        REMOVAL_REQUESTED
    }

    public InstanceEvent {
        Objects.requireNonNull(instanceId);
        Objects.requireNonNull(type);
        Objects.requireNonNull(occurredAt);
    }
}
