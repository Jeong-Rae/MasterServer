package org.codequistify.master.vw.domain;

import java.util.regex.Pattern;

public record InstanceId(String value) {
    public static final int LENGTH = 8;
    private static final Pattern FORMAT = Pattern.compile("[a-z0-9]{" + LENGTH + "}");

    public InstanceId {
        if (!isValid(value)) {
            throw new IllegalArgumentException("인스턴스 ID는 영문 소문자와 숫자로 구성된 %d자리여야 합니다.".formatted(LENGTH));
        }
    }

    public static boolean isValid(String value) {
        return value != null && FORMAT.matcher(value).matches();
    }
}
