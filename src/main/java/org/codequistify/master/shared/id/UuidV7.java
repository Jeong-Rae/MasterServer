package org.codequistify.master.shared.id;

import com.github.f4b6a3.uuid.UuidCreator;
import java.util.UUID;

public final class UuidV7 {
    private static final int VERSION = 7;
    private static final int RFC_VARIANT = 2;

    private UuidV7() {}

    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }

    public static boolean isValid(UUID value) {
        return value != null && value.version() == VERSION && value.variant() == RFC_VARIANT;
    }
}
