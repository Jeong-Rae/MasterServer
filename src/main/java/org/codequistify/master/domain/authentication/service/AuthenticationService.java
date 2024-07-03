package org.codequistify.master.domain.authentication.service;

import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.domain.player.mapper.PlayerMapper;
import org.codequistify.master.global.aspect.LogExecutionTime;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.global.jwt.TokenProvider;
import org.codequistify.master.global.jwt.dto.TokenInfo;
import org.codequistify.master.global.jwt.dto.TokenRequest;
import org.codequistify.master.global.jwt.dto.TokenResponse;
import org.codequistify.master.player.application.PlayerResult;
import org.codequistify.master.player.application.port.in.PlayerQuery;
import org.codequistify.master.player.domain.PlayerId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final PlayerAuthenticationRepository authenticationRepository;
    private final PlayerQuery playerQuery;

    private final TokenProvider tokenProvider;

    @Transactional
    @LogMonitoring
    public void logOut(PlayerId id) {
        authenticationRepository.saveRefreshTokenHash(id, null);
    }

    @Transactional(readOnly = true)
    @LogMonitoring
    public boolean checkEmailDuplication(String email) {
        return authenticationRepository.existsByUsername(email);
    }

    @Transactional(readOnly = true)
    public String generatePasswordResetToken(String email) {
        PlayerAuthenticationResult result = authenticationRepository
                .findByUsername(email)
                .filter(account -> account.authentication().hasLocalCredential())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.BAD_REQUEST));
        return tokenProvider.generateTempToken(result.authentication().playerId(), result.username());
    }

    @LogMonitoring
    @Transactional(readOnly = true)
    public TokenResponse regenerateAccessToken(TokenRequest request) {
        PlayerId id = tokenProvider.verifyRefreshToken(request.refreshToken());
        PlayerAuthenticationResult result = authenticationRepository
                .findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED));

        String accessToken = "";
        if (authenticationRepository.matchesRefreshTokenHash(id, hashRefreshToken(request.refreshToken()))) {
            PlayerResult player = playerQuery.findById(id);
            accessToken = tokenProvider.generateAccessToken(PlayerMapper.toProfile(player, result));
        }
        return new TokenResponse(request.refreshToken(), accessToken);
    }

    private byte[] hashRefreshToken(String refreshToken) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(refreshToken.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @LogExecutionTime
    public TokenInfo analyzeTokenInfo(String token) {
        Claims claims = tokenProvider.getClaims(token);
        if (claims == null) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.BAD_REQUEST);
        }

        String aud = claims.getAudience();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String iat = dateFormat.format(new Date(claims.getIssuedAt().getTime()));
        String exp = dateFormat.format(new Date(claims.getExpiration().getTime()));

        String iss = claims.getIssuer();
        List<String> roles = (List<String>) claims.get("role");
        boolean valid = tokenProvider.isValidatedToken(token);

        return new TokenInfo(aud, roles, iat, exp, iss, valid);
    }
}
