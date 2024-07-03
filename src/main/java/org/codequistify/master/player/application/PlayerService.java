package org.codequistify.master.player.application;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.application.port.in.PlayerQuery;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.PlayerId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService implements PlayerQuery {
    private final PlayerRepository playerRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PlayerResult> findAll() {
        return playerRepository.findAll().stream()
                .map(player -> new PlayerResult(player.id(), player.name(), player.experience()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerResult findById(PlayerId id) {
        Player player = playerRepository
                .findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND));
        return new PlayerResult(player.id(), player.name(), player.experience());
    }

    @Override
    @Transactional(readOnly = true)
    public void requirePlayer(PlayerId id) {
        if (!playerRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicatedName(String name) {
        return playerRepository.existsByNameIgnoreCase(name);
    }
}
