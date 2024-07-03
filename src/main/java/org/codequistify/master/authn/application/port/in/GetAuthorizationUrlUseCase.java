package org.codequistify.master.authn.application.port.in;

import org.codequistify.master.authn.domain.OAuthCredential.Provider;

public interface GetAuthorizationUrlUseCase {
    String execute(Provider provider);
}
