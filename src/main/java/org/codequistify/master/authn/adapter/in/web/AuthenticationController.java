package org.codequistify.master.authn.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.adapter.in.web.dto.SignInRequest;
import org.codequistify.master.authn.adapter.in.web.dto.SignInResponse;
import org.codequistify.master.authn.adapter.in.web.dto.SignUpRequest;
import org.codequistify.master.authn.adapter.in.web.dto.SocialSignInRequest;
import org.codequistify.master.authn.application.oauth.OAuthSignInResult;
import org.codequistify.master.authn.application.port.in.GetAuthorizationUrlUseCase;
import org.codequistify.master.authn.application.port.in.RegisterPlayerUseCase;
import org.codequistify.master.authn.application.port.in.SignInUseCase;
import org.codequistify.master.authn.application.port.in.SignInWithOAuthUseCase;
import org.codequistify.master.authn.application.registration.RegisterPlayerResult;
import org.codequistify.master.authn.application.signin.SignInResult;
import org.codequistify.master.authn.domain.OAuthCredential.Provider;
import org.codequistify.master.domain.player.dto.PlayerProfile;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.jwt.dto.TokenResponse;
import org.codequistify.master.global.util.BasicResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("refactor_authn_controller")
@RequiredArgsConstructor
@Tag(name = "Authentication")
@RequestMapping("api")
public class AuthenticationController {
    private final RegisterPlayerUseCase registerPlayer;
    private final SignInUseCase signIn;
    private final SignInWithOAuthUseCase signInWithOAuth;
    private final GetAuthorizationUrlUseCase getAuthorizationUrl;
    private final Logger LOGGER = LoggerFactory.getLogger(AuthenticationController.class);

    @Operation(
            summary = "POL 자체 회원가입",
            description =
                    """
                    자체 회원가입이다. name, email, password를 필수로 입력받는다.

                    에러 예시
                    - 메일 인증 실패 : `"error": "4402_EMAIL_VERIFIED_FAILURE_ERROR"`
                    - 메일 중복 : `"error": "4201_EMAIL_ALREADY_EXISTS_ERROR"`
                    - 다른 소셜 로그인 방식으로 가입: `"error": "4202_ EMAIL_ALREADY_EXISTS_OTHER_AUTH_ERROR`
                    - 비밀번호 조건 미충족: `"error": "4103_PASSWORD_POLICY_VIOLATION_ERROR"`
                    - 중복된 이름: `"error": "4106_DUPLICATE_NAME_ERROR"`
                    - 이름에 비속어 포함: `"error": "4105_PROFANITY_IN_NAME_ERROR"`
                    """)
    @LogMonitoring
    @PostMapping("/auth/signup")
    public ResponseEntity<SignInResponse> registerPlayer(
            @Valid @RequestBody SignUpRequest request, HttpServletResponse response) {
        RegisterPlayerResult result = registerPlayer.execute(request.name(), request.email(), request.password());

        PlayerProfile playerProfile = new PlayerProfile(
                result.playerId().value(), result.name(), result.username(), result.experience(), result.roles());

        TokenResponse tokenResponse = new TokenResponse("", "");
        SignInResponse signInResponse = new SignInResponse(playerProfile, tokenResponse);

        LOGGER.info("[registerPlayer] pol 회원가입, Player: {}", playerProfile.playerId());
        return ResponseEntity.status(HttpStatus.OK).body(signInResponse);
    }

    @Operation(summary = "POL 자체 로그인", description = "자체 로그인에는 username(로그인 이메일)과 password가 필요합니다.")
    @LogExecutionTime
    @PostMapping("/auth/sign-in")
    public ResponseEntity<SignInResponse> signIn(@Valid @RequestBody SignInRequest request) {
        SignInResult result = signIn.execute(request.username(), request.password());

        PlayerProfile playerProfile = new PlayerProfile(
                result.playerId().value(), result.name(), result.username(), result.experience(), result.roles());

        TokenResponse tokenResponse = new TokenResponse("", "");

        SignInResponse signInResponse = new SignInResponse(playerProfile, tokenResponse);

        LOGGER.info("[signIn] pol 로그인, Player: {}", playerProfile.playerId());
        return ResponseEntity.status(HttpStatus.OK).body(signInResponse);
    }

    @Operation(summary = "OAuth 로그인 URL 조회", description = "지정한 제공자의 로그인 화면으로 이동할 주소를 반환합니다.")
    @LogMonitoring
    @GetMapping("/auth/{provider}/url")
    public ResponseEntity<BasicResponse> getAuthorizationUrl(@PathVariable Provider provider) {
        String url = getAuthorizationUrl.execute(provider);

        BasicResponse response = BasicResponse.of(url);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "OAuth 로그인", description = "제공자가 발급한 code로 로그인하고, 처음이면 가입합니다.")
    @LogMonitoring
    @PostMapping("/auth/{provider}")
    public ResponseEntity<SignInResponse> signInWithOAuth(
            @PathVariable Provider provider, @Valid @RequestBody SocialSignInRequest request) {
        OAuthSignInResult result = signInWithOAuth.execute(provider, request.code());

        PlayerProfile playerProfile = new PlayerProfile(
                result.playerId().value(), result.name(), result.username(), result.experience(), result.roles());

        TokenResponse tokenResponse = new TokenResponse("", "");
        SignInResponse signInResponse = new SignInResponse(playerProfile, tokenResponse);
        return ResponseEntity.status(HttpStatus.OK).body(signInResponse);
    }
}
