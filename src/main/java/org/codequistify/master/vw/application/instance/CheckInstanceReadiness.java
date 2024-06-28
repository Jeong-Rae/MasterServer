package org.codequistify.master.vw.application.instance;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.port.in.CheckInstanceReadinessUseCase;
import org.codequistify.master.vw.application.port.out.InstanceResourceReadiness;
import org.codequistify.master.vw.application.port.out.StageImageCodeLookup;
import org.codequistify.master.vw.application.port.out.VirtualWorkspaceInstanceRepository;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CheckInstanceReadiness implements CheckInstanceReadinessUseCase {
    private final StageImageCodeLookup stageImageCodeLookup;
    private final VirtualWorkspaceInstanceRepository instances;
    private final InstanceResourceReadiness resourceReadiness;

    @Override
    @Transactional(readOnly = true)
    public InstanceReadinessResult execute(Player player, Long stageId) {
        String stageCode = stageImageCodeLookup.getImageCode(stageId);

        boolean ready = instances.findConnectionCandidatesByOwnerAndStage(player.getId(), stageId).stream()
                .map(VirtualWorkspaceInstance::id)
                .anyMatch(resourceReadiness::isReady);

        return new InstanceReadinessResult(player.getUid(), stageId, stageCode, ready);
    }
}
