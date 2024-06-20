package org.codequistify.master.vw.application.terminal;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.vw.domain.common.UriQuery;

public record TerminalAccess(String url, String query) {
    private static final String TERMINAL_HOST = "wss://lab.pol.or.kr";

    public static TerminalAccess forStage(Player player, Stage stage) {
        return forStage(player.getUid(), stage.imageCode());
    }

    public static TerminalAccess forStage(String playerUid, String stageCode) {
        UriQuery query = UriQuery.of(
                new UriQuery.Parameter("uid", playerUid.toLowerCase()),
                new UriQuery.Parameter("stage", stageCode.toLowerCase())
        );

        return new TerminalAccess(query.appendTo(TERMINAL_HOST), query.fullQueryString());
    }
}
