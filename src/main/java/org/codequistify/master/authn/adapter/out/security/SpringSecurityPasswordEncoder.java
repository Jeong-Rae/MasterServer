package org.codequistify.master.authn.adapter.out.security;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.domain.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringSecurityPasswordEncoder implements PasswordEncoder {
    private final org.springframework.security.crypto.password.PasswordEncoder delegate;

    @Override
    public String encode(String password) {
        return delegate.encode(password);
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        return delegate.matches(password, passwordHash);
    }
}
