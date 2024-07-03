package org.codequistify.master.authn.application.port.out;

import java.util.Optional;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.domain.OAuthCredential;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.player.domain.PlayerId;

public interface PlayerAuthenticationRepository {
    Optional<PlayerAuthenticationResult> findById(PlayerId id);

    Optional<PlayerAuthenticationResult> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<PlayerAuthenticationResult> findByOAuth(OAuthCredential identity);

    void register(PlayerAuthentication authentication, String username);

    void savePassword(PlayerAuthentication authentication);

    void saveRefreshTokenHash(PlayerId id, byte[] hash);

    boolean matchesRefreshTokenHash(PlayerId id, byte[] hash);

    void deleteAccount(PlayerId id);
}
