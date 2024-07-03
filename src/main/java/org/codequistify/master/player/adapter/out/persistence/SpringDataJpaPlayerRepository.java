package org.codequistify.master.player.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

public interface SpringDataJpaPlayerRepository extends Repository<PlayerEntity, UUID> {
    Optional<PlayerEntity> findById(UUID id);

    List<PlayerEntity> findAll();

    boolean existsById(UUID id);

    boolean existsByNameIgnoreCase(String name);

    PlayerEntity getReferenceById(UUID id);

    PlayerEntity save(PlayerEntity player);
}
