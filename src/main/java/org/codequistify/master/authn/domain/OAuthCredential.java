package org.codequistify.master.authn.domain;

import java.util.Objects;

public record OAuthCredential(Provider provider, String subject) {
    public OAuthCredential {
        Objects.requireNonNull(provider);
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("OAuth 사용자 식별자가 필요합니다.");
        }
    }

    public enum Provider {
        GOOGLE,
        KAKAO,
        NAVER,
        GITHUB,
        UNKNOWN;

        public static Provider from(String value) {
            return switch (value) {
                case "google" -> GOOGLE;
                case "kakao" -> KAKAO;
                case "naver" -> NAVER;
                case "github" -> GITHUB;
                default -> UNKNOWN;
            };
        }
    }
}
