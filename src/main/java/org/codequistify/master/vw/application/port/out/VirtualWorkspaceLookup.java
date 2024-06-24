package org.codequistify.master.vw.application.port.out;

public interface VirtualWorkspaceLookup {
    boolean exists(String playerUid, String stageCode);
}
