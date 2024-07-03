package org.codequistify.master.authn.application.registration;

import java.util.List;
import org.codequistify.master.player.domain.PlayerId;

public record RegisterPlayerResult(
        PlayerId playerId, String name, String username, Integer experience, List<String> roles) {}
