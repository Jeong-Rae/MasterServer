package org.codequistify.master.authn.application.oauth;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.port.in.SignInWithOAuthUseCase;
import org.codequistify.master.authn.application.port.out.OAuthProviderClient;
import org.codequistify.master.authn.domain.OAuthCredential;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SignInWithOAuth implements SignInWithOAuthUseCase {
    @Qualifier("oAuthProviderClients")
    private final Map<Provider, OAuthProviderClient> clients;

    private final SignInWithOAuthService signInService;

    @Override
    public OAuthSignInResult execute(Provider provider, String code) {
        OAuthProviderClient client = clients.get(provider);
        OAuthIdentityResult identity = client.fetchIdentity(code);

        OAuthCredential credential = new OAuthCredential(provider, identity.subject());
        return signInService.signIn(credential, identity);
    }
}
