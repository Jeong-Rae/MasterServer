package org.codequistify.master.player.application.port.out;

import java.util.List;
import java.util.Optional;
import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.PlayerId;

public interface PlayerRepository {
    Optional<Player> findById(PlayerId id);

    List<Player> findAll();

    boolean existsById(PlayerId id);

    boolean existsByNameIgnoreCase(String name);

    void save(Player player);

    void saveExperience(Player player);
}
