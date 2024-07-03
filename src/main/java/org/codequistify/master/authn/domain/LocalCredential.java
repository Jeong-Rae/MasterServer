package org.codequistify.master.authn.domain;

import java.util.Objects;

public final class LocalCredential {
    private final String email;
    private HashedPassword hashedPassword;

    LocalCredential(String email, HashedPassword hashedPassword) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("로컬 로그인 이메일이 필요합니다.");
        }
        this.email = email;
        replacePasswordHash(hashedPassword);
    }

    public HashedPassword hashedPassword() {
        return hashedPassword;
    }

    boolean hasEmail(String email) {
        return this.email.equals(email);
    }

    boolean matchesPassword(String password, PasswordEncoder passwordEncoder) {
        return password != null && passwordEncoder.matches(password, hashedPassword.value());
    }

    void replacePasswordHash(HashedPassword hashedPassword) {
        this.hashedPassword = Objects.requireNonNull(hashedPassword);
    }
}
