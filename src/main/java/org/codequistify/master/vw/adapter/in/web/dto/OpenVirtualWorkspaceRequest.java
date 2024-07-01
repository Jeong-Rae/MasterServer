package org.codequistify.master.vw.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record OpenVirtualWorkspaceRequest(@NotNull(message = "4107") Long stageId) {}
