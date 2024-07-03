package org.codequistify.master.authn.adapter.out.oauth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResourceOfGoogle(String id, String email, String name) {}
