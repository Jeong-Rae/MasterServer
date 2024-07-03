package org.codequistify.master.authn.adapter.out.oauth;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.adapter.out.oauth.dto.OAuthTokenRequest;
import org.codequistify.master.authn.adapter.out.oauth.dto.OAuthTokenResponse;
import org.codequistify.master.authn.adapter.out.oauth.dto.ResourceOfNaver;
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
public class NaverOAuthProviderClient implements OAuthProviderClient {
    private static final String AUTHORIZATION_URL_TEMPLATE =
            "https://nid.naver.com/oauth2.0/authorize?client_id=%s&redirect_uri=%s&response_type=code&state=%s";
    private static final String STATE = "pol";

    private final RestClient restClient;

    private final Logger LOGGER = LoggerFactory.getLogger(NaverOAuthProviderClient.class);

    @Value("${oauth2.naver.client-id}")
    private String CLIENT_ID;

    @Value("${oauth2.naver.client-secret}")
    private String CLIENT_SECRET;

    @Value("${oauth2.naver.redirect-uri}")
    private String REDIRECT_URI;

    @Value("${oauth2.naver.token-uri}")
    private String TOKEN_URI;

    @Value("${oauth2.naver.resource-uri}")
    private String RESOURCE_URI;

    @Override
    public Provider provider() {
        return Provider.NAVER;
    }

    /*
    네이버 소셜 로그인 주소 반환
     */
    @Override
    public String authorizationUrl() {
        return AUTHORIZATION_URL_TEMPLATE.formatted(
                CLIENT_ID,
                URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8),
                URLEncoder.encode(STATE, StandardCharsets.UTF_8));
    }

    @Override
    public OAuthIdentityResult fetchIdentity(String code) {
        OAuthTokenResponse token = fetchOAuthToken(code);
        ResourceOfNaver resource = fetchUserResource(token.accessToken());

        ResourceOfNaver.Identity identity = resource.response();
        return new OAuthIdentityResult(identity.id(), identity.email(), identity.name());
    }

    private OAuthTokenResponse fetchOAuthToken(String code) {
        MultiValueMap<String, String> body = new OAuthTokenRequest(code, CLIENT_ID)
                .withClientSecret(CLIENT_SECRET)
                .withState(STATE)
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
            LOGGER.info("[fetchOAuthToken] 토큰 요청 실패 {}", exception.getMessage());
            throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResourceOfNaver fetchUserResource(String accessToken) {
        try {
            ResourceOfNaver resource = restClient
                    .get()
                    .uri(URI.create(RESOURCE_URI))
                    .accept(MediaType.APPLICATION_JSON)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(ResourceOfNaver.class);

            ResourceOfNaver.Identity identity = resource == null ? null : resource.response();
            boolean hasUserId =
                    identity != null && identity.id() != null && !identity.id().isBlank();
            if (!hasUserId) {
                throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            return resource;
        } catch (RestClientException exception) {
            LOGGER.info("[fetchUserResource] 정보 요청 실패");
            throw new BusinessException(ErrorCode.OAUTH_COMMUNICATION_FAILURE, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static String convertUnicodeToString(String unicode) {
        StringBuilder string = new StringBuilder();
        String[] codeString = unicode.split("\\\\u");
        for (int i = 1; i < codeString.length; i++) {
            int code = Integer.parseInt(codeString[i], 16);
            string.append((char) code);
        }
        return string.toString();
    }
}
