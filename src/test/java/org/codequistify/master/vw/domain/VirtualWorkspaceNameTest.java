package org.codequistify.master.vw.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.codequistify.master.shared.fixture.PlayerFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Virtual Workspace 이름")
class VirtualWorkspaceNameTest {
    @Test
    void 스테이지_이미지_코드와_플레이어_UID를_소문자로_변환해_하이픈으로_연결합니다() {
        VirtualWorkspaceName name = new VirtualWorkspaceName("STAGE-1", PlayerFixture.DEFAULT_UID);

        String value = name.value();
        String stageImageCode = name.stageImageCode();
        String playerUid = name.playerUid();

        assertThat(value).isEqualTo("stage-1-pol-bddz1t-uubyomamtt");
        assertThat(stageImageCode).isEqualTo("stage-1");
        assertThat(playerUid).isEqualTo("pol-bddz1t-uubyomamtt");
    }
}
