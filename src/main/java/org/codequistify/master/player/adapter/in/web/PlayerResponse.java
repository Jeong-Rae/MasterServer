package org.codequistify.master.player.adapter.in.web;

import java.util.UUID;
import org.codequistify.master.player.application.PlayerResult;

public record PlayerResponse(UUID playerId, String name, Integer level) {
    static PlayerResponse from(PlayerResult result) {
        return new PlayerResponse(result.id().value(), result.name(), result.experience());
    }
}
