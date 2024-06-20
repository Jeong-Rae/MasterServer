package org.codequistify.master.vw.adapter.out.kubernetes;

import org.codequistify.master.domain.lab.client.FakeKubernetesResourceClient;
import org.codequistify.master.domain.lab.client.KubernetesResourceClient;
import org.codequistify.master.vw.domain.terminal.TerminalResourcePresence;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@DisplayName("터미널 리소스 조회")
class KubernetesTerminalResourceLookupTest {
    @Test
    void 이미지_코드와_UID를_소문자로_조립한_이름으로_Pod와_Service를_조회합니다() {
        KubernetesResourceClient client = mock(KubernetesResourceClient.class);
        given(client.existsPod("s1001-player-abc")).willReturn(true);
        given(client.existsService("s1001-player-abc")).willReturn(true);
        KubernetesTerminalResourceLookup lookup = new KubernetesTerminalResourceLookup(client);

        TerminalResourcePresence resources = lookup.findPresence("Player-ABC", "S1001");

        assertThat(resources).isEqualTo(new TerminalResourcePresence(true, true));
    }

    @Test
    void 로컬_Fake로_조회하면_터미널이_없다고_반환합니다() {
        KubernetesTerminalResourceLookup lookup = new KubernetesTerminalResourceLookup(new FakeKubernetesResourceClient());

        TerminalResourcePresence resources = lookup.findPresence("Player-ABC", "S1001");

        assertThat(resources.terminalExists()).isFalse();
    }
}
