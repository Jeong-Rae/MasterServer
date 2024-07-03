package org.codequistify.master.authn.adapter.in.web.dto;

import org.codequistify.master.domain.player.dto.PlayerProfile;
import org.codequistify.master.global.jwt.dto.TokenResponse;

public record SignInResponse(PlayerProfile profile, TokenResponse token) {}
