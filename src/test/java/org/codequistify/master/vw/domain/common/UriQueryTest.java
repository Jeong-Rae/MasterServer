package org.codequistify.master.vw.domain.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("URI 쿼리 조립")
class UriQueryTest {
    @Test
    void 특수_문자가_있는_파라미터를_URI_쿼리_문자열로_직렬화합니다() {
        UriQuery.Parameter player = new UriQuery.Parameter("user id", "player+a/b&구역=1");

        String fullQueryString = UriQuery.of(player).fullQueryString();

        assertThat(fullQueryString).isEqualTo("?user%20id=player%2Ba%2Fb%26%EA%B5%AC%EC%97%AD%3D1");
    }

    @Test
    void 파라미터_여러_개를_하나의_쿼리_문자열로_조합합니다() {
        UriQuery.Parameter player = new UriQuery.Parameter("uid", "player");
        UriQuery.Parameter stage = new UriQuery.Parameter("stage", "s1001");

        String fullQueryString = UriQuery.of(player, stage).fullQueryString();
        String queryWithoutPrefix = fullQueryString.substring(1);
        String[] serializedParameters = queryWithoutPrefix.split("&", -1);

        assertThat(fullQueryString).startsWith("?");
        assertThat(serializedParameters).containsExactlyInAnyOrder("uid=player", "stage=s1001");
    }

    @Test
    void 쿼리를_조립하면_파라미터의_입력_순서를_유지합니다() {
        UriQuery.Parameter stage = new UriQuery.Parameter("stage", "s1001");
        UriQuery.Parameter player = new UriQuery.Parameter("uid", "player");

        String fullQueryString = UriQuery.of(stage, player).fullQueryString();
        String queryWithoutPrefix = fullQueryString.substring(1);
        String[] serializedParameters = queryWithoutPrefix.split("&", -1);

        assertThat(serializedParameters).containsExactly("stage=s1001", "uid=player");
    }
}
