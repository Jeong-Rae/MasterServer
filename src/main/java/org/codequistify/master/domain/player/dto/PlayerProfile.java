package org.codequistify.master.domain.player.dto;

import java.util.List;
import java.util.UUID;

public record PlayerProfile(UUID playerId, String name, String username, Integer level, List<String> roles) {}
