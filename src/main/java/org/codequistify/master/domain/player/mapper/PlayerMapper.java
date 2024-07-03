package org.codequistify.master.domain.player.mapper;

import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.domain.player.dto.PlayerProfile;
import org.codequistify.master.player.application.PlayerResult;

public final class PlayerMapper {
    private PlayerMapper() {}

    public static PlayerProfile toProfile(PlayerResult player, PlayerAuthenticationResult authentication) {
        return new PlayerProfile(
                player.id().value(),
                player.name(),
                authentication.username(),
                player.experience(),
                authentication.roles());
    }
}
