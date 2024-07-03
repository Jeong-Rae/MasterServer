package org.codequistify.master.authn.adapter.out.oauth.dto;

import org.springframework.util.Assert;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

public final class OAuthTokenRequest {
    private final LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();

    public OAuthTokenRequest(String code, String clientId) {
        Assert.hasText(code, "OAuth 인증 코드가 필요합니다.");
        Assert.hasText(clientId, "OAuth 클라이언트 ID가 필요합니다.");

        form.set("code", code);
        form.set("client_id", clientId);
        form.set("grant_type", "authorization_code");
    }

    public OAuthTokenRequest withClientSecret(String clientSecret) {
        Assert.hasText(clientSecret, "OAuth 클라이언트 시크릿이 필요합니다.");
        form.set("client_secret", clientSecret);
        return this;
    }

    public OAuthTokenRequest withRedirectUri(String redirectUri) {
        Assert.hasText(redirectUri, "OAuth 리다이렉트 URI가 필요합니다.");
        form.set("redirect_uri", redirectUri);
        return this;
    }

    public OAuthTokenRequest withState(String state) {
        Assert.hasText(state, "OAuth state가 필요합니다.");
        form.set("state", state);
        return this;
    }

    public MultiValueMap<String, String> toFormData() {
        return form.deepCopy();
    }
}
