package org.codequistify.master.vw.application.port.in;

import org.codequistify.master.domain.player.domain.Player;
import org.codequistify.master.vw.application.instance.InstanceReadinessResult;

public interface CheckInstanceReadinessUseCase {
    InstanceReadinessResult execute(Player player, Long stageId);
}
