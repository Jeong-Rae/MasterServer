package org.codequistify.master.authn.domain;

import java.util.Objects;
import java.util.Set;
import org.codequistify.master.player.domain.PlayerId;

public record AuthenticatedPlayer(PlayerId playerId, String username, Set<String> authorities) {
    public AuthenticatedPlayer {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(username);
        authorities = Set.copyOf(authorities);
    }
}
