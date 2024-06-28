package org.codequistify.master.vw.application.instance;

import org.codequistify.master.vw.application.port.out.projection.RegisteredInstance;
import org.codequistify.master.vw.domain.VirtualWorkspaceInstance;

record InstanceRegistrationResult(VirtualWorkspaceInstance instance, RegisteredInstance existing) {
    static InstanceRegistrationResult inserted(VirtualWorkspaceInstance instance) {
        return new InstanceRegistrationResult(instance, null);
    }

    static InstanceRegistrationResult replayed(RegisteredInstance existing) {
        return new InstanceRegistrationResult(null, existing);
    }

    boolean isNew() {
        return instance != null;
    }
}
