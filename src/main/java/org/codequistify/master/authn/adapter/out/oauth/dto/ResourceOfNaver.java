package org.codequistify.master.authn.adapter.out.oauth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResourceOfNaver(Identity response) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Identity(String id, String email, String name) {}
}
