package org.codequistify.master.authn.application.port.in;

import org.codequistify.master.authn.application.registration.RegisterPlayerResult;

public interface RegisterPlayerUseCase {
    RegisterPlayerResult execute(String name, String email, String password);
}
