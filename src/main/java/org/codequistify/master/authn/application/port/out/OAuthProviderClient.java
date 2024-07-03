package org.codequistify.master.authn.application.port.out;

import org.codequistify.master.authn.application.oauth.OAuthIdentityResult;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;

public interface OAuthProviderClient {
    Provider provider();

    String authorizationUrl();

    OAuthIdentityResult fetchIdentity(String code);
}
