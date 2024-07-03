package org.codequistify.master.authn.application.oauth;

import java.util.List;
import org.codequistify.master.player.domain.PlayerId;

public record OAuthSignInResult(
        PlayerId playerId, String name, String username, Integer experience, List<String> roles) {}
