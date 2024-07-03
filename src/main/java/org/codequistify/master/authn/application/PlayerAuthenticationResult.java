package org.codequistify.master.authn.application;

import java.util.List;
import org.codequistify.master.authn.domain.PlayerAuthentication;

public record PlayerAuthenticationResult(PlayerAuthentication authentication, String username) {
    public List<String> roles() {
        return authentication.roles();
    }
}
