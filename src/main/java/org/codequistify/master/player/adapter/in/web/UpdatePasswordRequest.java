package org.codequistify.master.player.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

public record UpdatePasswordRequest(String rawPassword, @NotBlank(message = "4101") String password) {}
