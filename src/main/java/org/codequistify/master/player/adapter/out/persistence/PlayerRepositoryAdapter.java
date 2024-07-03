package org.codequistify.master.player.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.PlayerId;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PlayerRepositoryAdapter implements PlayerRepository {
    private final SpringDataJpaPlayerRepository repository;

    @Override
    public Optional<Player> findById(PlayerId id) {
        return repository.findById(id.value()).map(PlayerPersistenceMapper::toDomain);
    }

    @Override
    public List<Player> findAll() {
        return repository.findAll().stream()
                .map(PlayerPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(PlayerId id) {
        return repository.existsById(id.value());
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return repository.existsByNameIgnoreCase(name);
    }

    @Override
    public void save(Player player) {
        repository.save(PlayerPersistenceMapper.toEntity(player));
    }

    @Override
    public void saveExperience(Player player) {
        repository.getReferenceById(player.id().value()).updateExperience(player.experience());
    }
}
