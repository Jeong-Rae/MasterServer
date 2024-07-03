package org.codequistify.master.authn.application.port.in;

import org.codequistify.master.authn.application.signin.SignInResult;

public interface SignInUseCase {
    SignInResult execute(String username, String password);
}
