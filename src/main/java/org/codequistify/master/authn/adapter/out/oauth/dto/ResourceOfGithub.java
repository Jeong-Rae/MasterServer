package org.codequistify.master.authn.adapter.out.oauth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResourceOfGithub(Long id, String login, String name) {}
