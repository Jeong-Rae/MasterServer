package org.codequistify.master.player.adapter.out.persistence;

import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.PlayerId;

final class PlayerPersistenceMapper {
    private PlayerPersistenceMapper() {}

    static Player toDomain(PlayerEntity entity) {
        return new Player(
                new PlayerId(entity.getId()),
                entity.getName(),
                entity.getRepresentativeEmail(),
                entity.getExperience());
    }

    static PlayerEntity toEntity(Player player) {
        return new PlayerEntity(player.id().value(), player.name(), player.email(), player.experience());
    }
}
