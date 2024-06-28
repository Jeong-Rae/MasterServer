package org.codequistify.master.vw.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.codequistify.master.vw.domain.InstanceId;
import org.codequistify.master.vw.domain.InstanceStatus;

@Entity
@Table(
        name = "virtual_workspace_instance",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_vw_instance_request",
                    columnNames = {"owner_id", "stage_id", "operation", "idempotency_key"}),
            @UniqueConstraint(name = "uk_vw_instance_replacement", columnNames = "replaced_instance_id")
        })
@Getter(AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class VirtualWorkspaceInstanceEntity {
    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private long ownerId;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "operation", updatable = false)
    private Operation operation;

    @Column(name = "idempotency_key", updatable = false)
    private String idempotencyKey;

    @Column(name = "replaced_instance_id", length = 36, updatable = false)
    private String replacedInstanceId;

    enum Operation {
        CREATE,
        RECREATE;

        static Operation fromReplacement(InstanceId replacedInstanceId) {
            return replacedInstanceId == null ? CREATE : RECREATE;
        }
    }
}
