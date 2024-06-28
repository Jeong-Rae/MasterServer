package org.codequistify.master.vw.application.instance;

import org.codequistify.master.vw.application.shell.ShellAccessResult;
import org.codequistify.master.vw.domain.InstanceId;

public record InstanceCreationResult(InstanceId instanceId, String url, String query, boolean ready) {
    static InstanceCreationResult accepted(InstanceId instanceId, ShellAccessResult access) {
        return new InstanceCreationResult(instanceId, access.url(), access.query(), false);
    }

    static InstanceCreationResult ready(InstanceId instanceId, ShellAccessResult access) {
        return new InstanceCreationResult(instanceId, access.url(), access.query(), true);
    }
}
