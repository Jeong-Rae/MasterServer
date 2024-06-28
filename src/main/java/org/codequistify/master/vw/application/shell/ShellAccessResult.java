package org.codequistify.master.vw.application.shell;

import org.codequistify.master.shared.http.UriQuery;

public record ShellAccessResult(String url, String query) {
    private static final String SHELL_BASE_URL = "wss://lab.pol.or.kr";

    public static ShellAccessResult forStage(String playerUid, String stageCode) {
        UriQuery query = UriQuery.of(
                new UriQuery.Parameter("uid", playerUid.toLowerCase()),
                new UriQuery.Parameter("stage", stageCode.toLowerCase()));

        return new ShellAccessResult(query.appendTo(SHELL_BASE_URL), query.fullQueryString());
    }
}
