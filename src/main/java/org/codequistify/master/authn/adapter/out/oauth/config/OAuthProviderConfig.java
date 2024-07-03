package org.codequistify.master.authn.adapter.out.oauth.config;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codequistify.master.authn.application.port.out.OAuthProviderClient;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OAuthProviderConfig {
    @Bean
    Map<Provider, OAuthProviderClient> oAuthProviderClients(List<OAuthProviderClient> clients) {
        return clients.stream()
                .collect(Collectors.toUnmodifiableMap(OAuthProviderClient::provider, Function.identity()));
    }
}
