package org.codequistify.master.player.application.port.in;

import org.codequistify.master.player.domain.PlayerId;

public interface PlayerCommands {
    int increaseExp(PlayerId id, int points);

    void register(PlayerId id, String name, String email);

    void updatePassword(PlayerId id, String rawPassword, String password);

    void resetPassword(PlayerId id, String username, String password);

    void deletePlayer(PlayerId id);
}
