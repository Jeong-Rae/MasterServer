package org.codequistify.master.authn.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record SignInRequest(@NotBlank String username, @NotBlank String password) {}
