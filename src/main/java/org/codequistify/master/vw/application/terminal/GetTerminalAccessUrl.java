package org.codequistify.master.vw.application.terminal;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.domain.stage.domain.Stage;
import org.codequistify.master.domain.stage.service.StageSearchService;
import org.codequistify.master.vw.application.port.in.GetTerminalAccessUrlUseCase;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetTerminalAccessUrl implements GetTerminalAccessUrlUseCase {
    private final StageSearchService stageSearchService;

    @Override
    public TerminalAccess execute(Player player, Long stageId) {
        Stage stage = stageSearchService.getStageById(stageId);
        return TerminalAccess.forStage(player, stage);
    }
}
