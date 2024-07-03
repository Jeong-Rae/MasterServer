package org.codequistify.master.authn.adapter.out.oauth;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.adapter.out.oauth.dto.OAuthTokenRequest;
import org.codequistify.master.authn.adapter.out.oauth.dto.OAuthTokenResponse;
import org.codequistify.master.authn.adapter.out.oauth.dto.ResourceOfGoogle;
import org.codequistify.master.authn.application.oauth.OAuthIdentityResult;
import org.codequistify.master.authn.application.port.out.OAuthProviderClient;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
@RequiredArgsConstructor
public class GoogleOAuthProviderClient implements OAuthProviderClient {
    private static final String AUTHORIZATION_URL_TEMPLATE =
            "https://accounts.google.com/o/oauth2/auth?client_id=%s&redirect_uri=%s&response_type=code&scope=email%%20profile";

    private final Logger LOGGER = LoggerFactory.getLogger(GoogleOAuthProviderClient.class);
    private final RestClient restClient;

    @Value("${oauth2.google.client-id}")
    private String CLIENT_ID;

    @Value("${oauth2.google.client-secret}")
    private String CLIENT_SECRET;

    @Value("${oauth2.google.redirect-uri}")
    private String REDIRECT_URI;

    @Value("${oauth2.google.token-uri}")
    private String TOKEN_URI;

    @Value("${oauth2.google.resource-uri}")
    private String RESOURCE_URI;

    @Override
    public Provider provider() {
        return Provider.GOOGLE;
    }

    /*
    구글 소셜 로그인 주소 반환
     */
    @Override
    public String authorizationUrl() {
        return AUTHORIZATION_URL_TEMPLATE.formatted(CLIENT_ID, REDIRECT_URI);
    }

    @Override
    public OAuthIdentityResult fetchIdentity(String code) {
        OAuthTokenResponse token = fetchOAuthToken(code);
        ResourceOfGoogle resource = fetchUserResource(token.accessToken());

        return new OAuthIdentityResult(resource.id(), resource.email(), resource.name());
    }

    private OAuthTokenResponse fetchOAuthToken(String code) {
        MultiValueMap<String, String> body = new OAuthTokenRequest(code, CLIENT_ID)
                .withClientSecret(CLIENT_SECRET)
                .withRedirectUri(REDIRECT_URI)
                .toFormData();

        try {
            OAuthTokenResponse token = restClient
                    .post()
                    .uri(URI.create(TOKEN_URI))
                    .accept(MediaType.APPLICATION_JSON)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(OAuthTokenResponse.class);

            boolean hasAccessToken = token != null
                    && token.accessToken() != null
                    && !token.accessToken().isBlank();
            if (!hasAccessToken) {
                throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            return token;
        } catch (RestClientException exception) {
            LOGGER.info("[fetchOAuthToken] 토큰 요청 실패");
            throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResourceOfGoogle fetchUserResource(String accessToken) {
        try {
            ResourceOfGoogle resource = restClient
                    .get()
                    .uri(URI.create(RESOURCE_URI))
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(ResourceOfGoogle.class);

            boolean hasUserId =
                    resource != null && resource.id() != null && !resource.id().isBlank();
            if (!hasUserId) {
                throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            return resource;
        } catch (RestClientException exception) {
            LOGGER.info("[fetchUserResource] 정보 요청 실패");
            throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
