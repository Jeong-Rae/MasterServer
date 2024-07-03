package org.codequistify.master.player.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codequistify.master.shared.fixture.PlayerFixture.DEFAULT_PLAYER_ID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("플레이어 경험치")
class PlayerTest {
    @Test
    void 경험치를_얻으면_기존_경험치에_합산합니다() {
        Player player = new Player(new PlayerId(DEFAULT_PLAYER_ID), "플레이어", "player@example.com", 450);

        player.gainExperience(75);

        int experience = player.experience();
        assertThat(experience).isEqualTo(525);
    }

    @ParameterizedTest(name = "경험치가 {0}이면 레벨은 {1}입니다")
    @CsvSource({"499, 0", "500, 1", "501, 1"})
    void 경험치_500점마다_레벨이_오릅니다(int experience, int expectedLevel) {
        Player player = new Player(new PlayerId(DEFAULT_PLAYER_ID), "플레이어", "player@example.com", experience);

        int level = player.level();

        assertThat(level).isEqualTo(expectedLevel);
    }

    @Test
    void 기존_프로필에_값이_없으면_그대로_조회합니다() {
        Player player = new Player(new PlayerId(DEFAULT_PLAYER_ID), null, null, null);

        String name = player.name();
        String email = player.email();
        Integer experience = player.experience();

        assertThat(name).isNull();
        assertThat(email).isNull();
        assertThat(experience).isNull();
    }
}
