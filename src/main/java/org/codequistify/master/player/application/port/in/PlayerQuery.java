package org.codequistify.master.player.application.port.in;

import java.util.List;
import org.codequistify.master.player.application.PlayerResult;
import org.codequistify.master.player.domain.PlayerId;

public interface PlayerQuery {
    List<PlayerResult> findAll();

    PlayerResult findById(PlayerId id);

    void requirePlayer(PlayerId id);

    boolean isDuplicatedName(String name);
}
