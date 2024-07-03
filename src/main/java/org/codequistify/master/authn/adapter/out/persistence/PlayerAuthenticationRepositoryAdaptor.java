package org.codequistify.master.authn.adapter.out.persistence;

import java.security.MessageDigest;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.authn.domain.OAuthCredential;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.adapter.out.persistence.PlayerEntity;
import org.codequistify.master.player.adapter.out.persistence.SpringDataJpaPlayerRepository;
import org.codequistify.master.player.domain.PlayerId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PlayerAuthenticationRepositoryAdaptor implements PlayerAuthenticationRepository {
    private final SpringDataJpaPlayerAuthenticationRepository repository;
    private final SpringDataJpaPlayerRepository playerRepository;

    @Override
    public Optional<PlayerAuthenticationResult> findById(PlayerId id) {
        return repository.findByPlayerId(id.value()).map(PlayerAuthenticationMapper::toResult);
    }

    @Override
    public Optional<PlayerAuthenticationResult> findByUsername(String username) {
        return repository.findByUsername(username).map(PlayerAuthenticationMapper::toResult);
    }

    @Override
    public Optional<PlayerAuthenticationResult> findByOAuth(OAuthCredential identity) {
        return repository
                .findByOauthCredentialProviderAndOauthCredentialProviderSubject(
                        identity.provider().name(), identity.subject())
                .map(PlayerAuthenticationMapper::toResult)
                .filter(result -> result.authentication().matchesOAuth(identity));
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    @Override
    public void register(PlayerAuthentication authentication, String username) {
        PlayerEntity player = playerRepository
                .findById(authentication.playerId().value())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST));
        LocalCredentialEntity local = authentication.hasLocalCredential()
                ? new LocalCredentialEntity(
                        authentication.localCredential().hashedPassword().value())
                : null;
        OAuthCredentialEntity oauth = null;
        PlayerAuthenticationEntity.Method method = PlayerAuthenticationEntity.Method.POL;
        if (authentication.hasOAuthCredential()) {
            OAuthCredential identity = authentication.oauthCredential();
            oauth = new OAuthCredentialEntity(identity.provider().name(), identity.subject());
            method = PlayerAuthenticationEntity.Method.OAUTH;
        }
        repository.save(new PlayerAuthenticationEntity(player, username, method, local, oauth, authentication.roles()));
    }

    @Override
    public void savePassword(PlayerAuthentication authentication) {
        PlayerAuthenticationEntity entity = repository
                .findByPlayerId(authentication.playerId().value())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST));
        entity.getLocalCredential()
                .updatePasswordHash(
                        authentication.localCredential().hashedPassword().value());
    }

    @Override
    public void saveRefreshTokenHash(PlayerId id, byte[] hash) {
        PlayerAuthenticationEntity entity = repository
                .findByPlayerId(id.value())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST));
        entity.updateRefreshTokenHash(hash);
    }

    @Override
    public boolean matchesRefreshTokenHash(PlayerId id, byte[] hash) {
        return repository
                .findByPlayerId(id.value())
                .map(entity -> MessageDigest.isEqual(entity.getRefreshTokenHash(), hash))
                .orElse(false);
    }

    @Override
    public void deleteAccount(PlayerId id) {
        repository.findByPlayerId(id.value()).ifPresent(repository::delete);
    }
}
