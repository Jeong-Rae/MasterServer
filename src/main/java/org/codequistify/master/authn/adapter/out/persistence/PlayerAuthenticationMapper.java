package org.codequistify.master.authn.adapter.out.persistence;

import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.domain.HashedPassword;
import org.codequistify.master.authn.domain.OAuthCredential;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.player.domain.PlayerId;

final class PlayerAuthenticationMapper {
    private PlayerAuthenticationMapper() {}

    static PlayerAuthenticationResult toResult(PlayerAuthenticationEntity entity) {
        PlayerId id = new PlayerId(entity.getPlayer().getId());
        LocalCredentialEntity local = entity.getLocalCredential();
        OAuthCredentialEntity oauth = entity.getOauthCredential();
        HashedPassword hashedPassword = local == null ? null : new HashedPassword(local.getHashedPassword());
        OAuthCredential credential = oauth == null
                ? null
                : new OAuthCredential(
                        OAuthCredential.Provider.valueOf(oauth.getProvider()), oauth.getProviderSubject());

        String username = entity.getUsername();
        PlayerAuthentication authentication =
                PlayerAuthentication.restore(id, username, hashedPassword, credential, entity.getRoles());
        return new PlayerAuthenticationResult(authentication, username);
    }
}
