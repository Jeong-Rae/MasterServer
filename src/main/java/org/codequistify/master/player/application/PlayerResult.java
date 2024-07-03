package org.codequistify.master.player.application;

import org.codequistify.master.player.domain.PlayerId;

public record PlayerResult(PlayerId id, String name, Integer experience) {}
