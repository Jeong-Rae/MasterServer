package org.codequistify.master.vw.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataJpaInstanceRepository extends JpaRepository<VirtualWorkspaceInstanceEntity, String> {}
