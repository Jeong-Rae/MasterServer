package org.codequistify.master.authn.domain;

import java.util.regex.Pattern;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public final class Password {
    private static final Pattern RULE = Pattern.compile("^(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*#?&])[a-z\\d@$!%*#?&]{8,}$");

    private final String value;

    public Password(String value) {
        if (value == null || !RULE.matcher(value).matches()) {
            throw new IllegalArgumentException("가입 비밀번호가 정책을 충족하지 않습니다.");
        }
        this.value = value;
    }

    HashedPassword encode(PasswordEncoder passwordEncoder) {
        return new HashedPassword(passwordEncoder.encode(value));
    }
}
