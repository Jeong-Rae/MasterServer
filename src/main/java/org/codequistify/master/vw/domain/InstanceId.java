package org.codequistify.master.vw.domain;

public record InstanceId(String value) {
    public InstanceId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("인스턴스 ID가 필요합니다.");
        }
    }
}
