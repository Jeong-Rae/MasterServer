package org.codequistify.master.player.application;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.authn.domain.PasswordEncoder;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.application.port.in.PlayerCommands;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.PlayerId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerCommandService implements PlayerCommands {
    private final PlayerRepository playerRepository;
    private final PlayerAuthenticationRepository playerAuthenticationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public int increaseExp(PlayerId id, int points) {
        Player player = playerRepository
                .findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND));
        player.gainExperience(points);
        playerRepository.saveExperience(player);
        return player.experience();
    }

    @Override
    @Transactional
    public void register(PlayerId id, String name, String email) {
        playerRepository.save(new Player(id, name, email, 0));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void updatePassword(PlayerId id, String rawPassword, String password) {
        PlayerAuthentication authentication = findAuthentication(id);
        if (!authentication.changePassword(rawPassword, password, passwordEncoder)) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_OR_PASSWORD, HttpStatus.BAD_REQUEST);
        }
        playerAuthenticationRepository.savePassword(authentication);
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void resetPassword(PlayerId id, String username, String password) {
        PlayerAuthentication authentication = findAuthentication(id);
        if (!authentication.resetPassword(username, password, passwordEncoder)) {
            throw new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST);
        }
        playerAuthenticationRepository.savePassword(authentication);
    }

    @Override
    @Transactional
    @LogMonitoring
    public void deletePlayer(PlayerId id) {
        playerAuthenticationRepository.deleteAccount(id);
        playerRepository
                .findById(id)
                .ifPresent(player -> playerRepository.save(new Player(id, null, null, player.experience())));
    }

    private PlayerAuthentication findAuthentication(PlayerId id) {
        return playerAuthenticationRepository
                .findById(id)
                .map(PlayerAuthenticationResult::authentication)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST));
    }
}
