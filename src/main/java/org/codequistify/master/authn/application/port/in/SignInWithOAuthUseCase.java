package org.codequistify.master.authn.application.port.in;

import org.codequistify.master.authn.application.oauth.OAuthSignInResult;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;

public interface SignInWithOAuthUseCase {
    OAuthSignInResult execute(Provider provider, String code);
}
