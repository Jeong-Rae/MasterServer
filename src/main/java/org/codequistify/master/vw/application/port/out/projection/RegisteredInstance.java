package org.codequistify.master.vw.application.port.out.projection;

import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;

public record RegisteredInstance(InstanceId instanceId, InstanceStatus status, InstanceId replacedInstanceId) {
    public RegisteredInstance(String instanceId, InstanceStatus status, String replacedInstanceId) {
        this(
                new InstanceId(instanceId),
                status,
                replacedInstanceId == null ? null : new InstanceId(replacedInstanceId));
    }
}
