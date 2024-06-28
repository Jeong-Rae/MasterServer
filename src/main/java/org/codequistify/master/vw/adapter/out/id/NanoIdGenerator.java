package org.codequistify.master.vw.adapter.out.id;

import java.security.SecureRandom;
import org.codequistify.master.vw.application.port.out.InstanceIdGenerator;
import org.codequistify.master.vw.domain.InstanceId;
import org.springframework.stereotype.Component;

@Component
final class NanoIdGenerator implements InstanceIdGenerator {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    @Override
    public InstanceId generate() {
        char[] id = new char[LENGTH];
        for (int index = 0; index < id.length; index++) {
            id[index] = ALPHABET.charAt(random.nextInt(ALPHABET.length()));
        }
        return new InstanceId(new String(id));
    }
}
