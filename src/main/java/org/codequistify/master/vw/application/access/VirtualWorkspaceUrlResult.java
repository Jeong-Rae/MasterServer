package org.codequistify.master.vw.application.access;

import org.springframework.web.util.UriComponentsBuilder;

public record VirtualWorkspaceUrlResult(String url) {
    private static final String BASE_URL = "wss://lab.pol.or.kr";

    static VirtualWorkspaceUrlResult forStage(long stageId) {
        String url = UriComponentsBuilder.fromUriString(BASE_URL)
                .pathSegment("vw", "{stageId}", "access")
                .encode()
                .buildAndExpand(stageId)
                .toUriString();
        return new VirtualWorkspaceUrlResult(url);
    }
}
