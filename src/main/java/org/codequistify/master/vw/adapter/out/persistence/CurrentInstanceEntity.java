package org.codequistify.master.vw.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "virtual_workspace")
@IdClass(CurrentInstanceEntity.Key.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CurrentInstanceEntity {
    @Id
    private long ownerId;

    @Id
    private long stageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_instance_id")
    private VirtualWorkspaceInstanceEntity currentInstance;

    @EqualsAndHashCode
    @NoArgsConstructor
    public static class Key implements Serializable {
        private long ownerId;
        private long stageId;
    }
}
