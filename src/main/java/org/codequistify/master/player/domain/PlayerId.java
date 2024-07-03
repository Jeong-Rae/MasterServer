package org.codequistify.master.player.domain;

import java.nio.ByteBuffer;
import java.util.UUID;
import org.codequistify.master.shared.id.UuidV7;

public record PlayerId(UUID value) {
    public static final int BYTE_LENGTH = 16;

    public PlayerId {
        boolean isValid = UuidV7.isValid(value);
        if (!isValid) {
            throw new IllegalArgumentException("플레이어 ID는 UUID v7이어야 합니다.");
        }
    }

    static PlayerId generate() {
        return new PlayerId(UuidV7.generate());
    }

    public byte[] toBytes() {
        return ByteBuffer.allocate(BYTE_LENGTH)
                .putLong(value.getMostSignificantBits())
                .putLong(value.getLeastSignificantBits())
                .array();
    }
}
