package org.codequistify.master.vw.adapter.in.web;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.port.in.CreateTerminalUseCase;
import org.codequistify.master.vw.application.terminal.TerminalAccess;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("터미널 생성 응답")
class TerminalCreationControllerTest {
    @Test
    void 터미널을_생성하면_HTTP_200과_접속_정보를_반환합니다() {
        TerminalAccess access = TerminalAccess.forStage("player", "S1001");
        CreateTerminalUseCase createTerminal = (playerId, playerUid, stageId) -> access;
        TerminalCreationController controller = new TerminalCreationController(createTerminal);
        Player player = Player.builder().id(7L).uid("player").build();

        ResponseEntity<TerminalAccess> response = controller.create(player, 11L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(access);
    }
}
