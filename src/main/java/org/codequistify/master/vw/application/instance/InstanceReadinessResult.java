package org.codequistify.master.vw.application.instance;

public record InstanceReadinessResult(String uid, Long stageId, String stageCode, boolean ready) {}
