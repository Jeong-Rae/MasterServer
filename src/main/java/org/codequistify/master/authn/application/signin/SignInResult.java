package org.codequistify.master.authn.application.signin;

import java.util.List;
import org.codequistify.master.player.domain.PlayerId;

public record SignInResult(PlayerId playerId, String name, String username, Integer experience, List<String> roles) {}
