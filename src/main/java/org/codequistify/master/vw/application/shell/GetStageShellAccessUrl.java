package org.codequistify.master.vw.application.shell;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.port.in.GetStageShellAccessUrlUseCase;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetStageShellAccessUrl implements GetStageShellAccessUrlUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;

    @Override
    @Transactional(readOnly = true)
    public ShellAccessResult execute(Player player, Long stageId) {
        String stageCode = stageImageCodeLookup.getImageCode(stageId);
        return ShellAccessResult.forStage(player.getUid(), stageCode);
    }
}
