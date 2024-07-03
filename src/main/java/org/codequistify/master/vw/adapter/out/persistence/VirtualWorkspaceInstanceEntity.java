package org.codequistify.master.vw.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;

@Entity
@Table(name = "virtual_workspace_instance")
@Getter(AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class VirtualWorkspaceInstanceEntity {
    @Id
    @Column(name = "id", length = InstanceId.LENGTH, nullable = false, updatable = false)
    private String id;

    @Column(name = "owner_id", length = 36, nullable = false, updatable = false)
    private String ownerId;

    @Column(name = "stage_id", nullable = false, updatable = false)
    private long stageId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InstanceStatus status;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "provisioned_at")
    private Instant provisionedAt;

    @Column(name = "removed_at")
    private Instant removedAt;
}
