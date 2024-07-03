package org.codequistify.master.authn.adapter.out.oauth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResourceOfKakao(Long id, @JsonProperty("kakao_account") Account account) {
    public String email() {
        return account == null ? null : account.email();
    }

    public String nickname() {
        boolean hasProfile = account != null && account.profile() != null;
        if (!hasProfile) {
            return null;
        }

        return account.profile().nickname();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Account(String email, Profile profile) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(String nickname) {}
}
