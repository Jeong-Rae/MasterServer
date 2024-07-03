package org.codequistify.master.authn.application.oauth;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.port.in.GetAuthorizationUrlUseCase;
import org.codequistify.master.authn.application.port.out.OAuthProviderClient;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetAuthorizationUrl implements GetAuthorizationUrlUseCase {
    @Qualifier("oAuthProviderClients")
    private final Map<Provider, OAuthProviderClient> clients;

    @Override
    public String execute(Provider provider) {
        OAuthProviderClient client = clients.get(provider);
        return client.authorizationUrl();
    }
}
