package org.codequistify.master.authn.application.oauth;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.authn.domain.OAuthCredential;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignInWithOAuthService {
    private final PlayerAuthenticationRepository authenticationRepository;
    private final PlayerRepository playerRepository;

    @Transactional
    public OAuthSignInResult signIn(OAuthCredential credential, OAuthIdentityResult identity) {
        Optional<PlayerAuthenticationResult> existingAccount = authenticationRepository.findByOAuth(credential);
        boolean hasExistingAccount = existingAccount.isPresent();
        if (hasExistingAccount) {
            return signInExistingPlayer(existingAccount.get());
        }

        return registerAndSignIn(credential, identity);
    }

    private OAuthSignInResult signInExistingPlayer(PlayerAuthenticationResult account) {
        Player player = playerRepository
                .findById(account.authentication().playerId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND));

        return new OAuthSignInResult(
                player.id(), player.name(), account.username(), player.experience(), account.roles());
    }

    private OAuthSignInResult registerAndSignIn(OAuthCredential credential, OAuthIdentityResult identity) {
        Player player = registerNewPlayer(identity);

        PlayerAuthentication authentication = PlayerAuthentication.registerOAuth(player.id(), credential);
        authenticationRepository.register(authentication, identity.username());

        return new OAuthSignInResult(
                player.id(), player.name(), identity.username(), player.experience(), authentication.roles());
    }

    private Player registerNewPlayer(OAuthIdentityResult identity) {
        String username = identity.username();
        boolean isUsernameMissing = username == null || username.isBlank();
        if (isUsernameMissing) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_OR_PASSWORD, HttpStatus.BAD_REQUEST);
        }

        boolean isUsernameTaken = authenticationRepository.existsByUsername(username);
        if (isUsernameTaken) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS, HttpStatus.BAD_REQUEST);
        }

        Player player = Player.create(identity.name(), username);
        playerRepository.save(player);
        return player;
    }
}
