package org.codequistify.master.vw.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record CreateInstanceRequest(@NotNull(message = "4101") Long stageId) {}
