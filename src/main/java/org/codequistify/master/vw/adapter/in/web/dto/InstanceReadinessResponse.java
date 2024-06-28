package org.codequistify.master.vw.adapter.in.web.dto;

public record InstanceReadinessResponse(String uid, Long stageId, String stageCode, boolean ready) {}
