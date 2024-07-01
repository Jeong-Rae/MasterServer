package org.codequistify.master.vw.application.instance;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.vw.application.port.out.InstanceResourceReadiness;
import org.codequistify.master.vw.domain.InstanceStatus;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InstanceAccessReadiness {
    private final InstanceResourceReadiness resourceReadiness;

    public boolean isReady(VirtualWorkspaceInstance instance) {
        return instance.status() == InstanceStatus.ACTIVE && resourceReadiness.isReady(instance.id());
    }
}
