package org.codequistify.master.shared.fixture;

import java.time.Instant;
import java.util.UUID;

public final class DefaultFixture {
    public static final UUID DEFAULT_UUID = UUID.fromString("803f822c-e64a-4e10-92d0-5ab7dc4144cf");
    public static final String DEFAULT_NANO_ID = "abc123xy";
    public static final Instant BASE_INSTANT = Instant.parse("2024-04-27T20:00:00Z");

    private DefaultFixture() {}
}
