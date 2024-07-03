package org.codequistify.master.global.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.domain.AuthenticatedPlayer;
import org.codequistify.master.authn.domain.PlayerRoleType;
import org.codequistify.master.domain.player.dto.PlayerProfile;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenProvider {
    private static final String USERNAME = "username";

    @Value("${jwt.secret}")
    private String JWT_SECRET = "";

    private Key KEY;
    private final String ISS = "api.pol.or.kr";
    private final Long ACCESS_VALIDITY_TIME = 60 * 60 * 1000L;
    private final Long REFRESH_VALIDITY_TIME = 7 * 24 * 60 * 60 * 1000L;
    private final Logger LOGGER = LoggerFactory.getLogger(TokenProvider.class);

    @PostConstruct
    protected void init() {
        KEY = new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), SignatureAlgorithm.HS256.getJcaName());
    }

    public String generateAccessToken(PlayerProfile response) {
        Claims claims = claimsWithUsername(response.username());
        claims.put("role", response.roles());
        Date now = new Date();

        return Jwts.builder()
                .setClaims(claims)
                .setAudience(response.playerId().toString())
                .setIssuedAt(now)
                .setIssuer(ISS)
                .setExpiration(new Date(now.getTime() + ACCESS_VALIDITY_TIME))
                .signWith(KEY)
                .compact();
    }

    public String generateTempToken(PlayerId playerId, String username) {
        Claims claims = claimsWithUsername(username);
        claims.put("role", List.of(PlayerRoleType.TEMPORARY.name()));
        Date now = new Date();

        return Jwts.builder()
                .setClaims(claims)
                .setAudience(playerId.value().toString())
                .setIssuedAt(now)
                .setIssuer(ISS)
                .setExpiration(new Date(now.getTime() + ACCESS_VALIDITY_TIME / 6))
                .signWith(KEY)
                .compact();
    }

    public String generateRefreshToken(PlayerProfile response) {
        Claims claims = claimsWithUsername(response.username());
        Date now = new Date();

        return Jwts.builder()
                .setClaims(claims)
                .setAudience(response.playerId().toString())
                .setIssuedAt(now)
                .setIssuer(ISS)
                .setExpiration(new Date(now.getTime() + REFRESH_VALIDITY_TIME))
                .signWith(KEY)
                .compact();
    }

    private Claims claimsWithUsername(String username) {
        boolean isMissingUsername = username == null || username.isBlank();
        if (isMissingUsername) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_OR_PASSWORD, HttpStatus.BAD_REQUEST);
        }

        Claims claims = Jwts.claims();
        claims.put(USERNAME, username);
        return claims;
    }

    public Claims getClaims(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder().setSigningKey(KEY).build().parseClaimsJws(token);

            return claims.getBody();
        } catch (IllegalArgumentException exception) {
            LOGGER.info("잘못된 JWT 토큰");
            return null;
        } catch (SecurityException | MalformedJwtException exception) {
            LOGGER.info("잘못된 JWT 서명");
            return null;
        } catch (RuntimeException exception) {
            LOGGER.info("valid token error");
            return null;
        }
    }

    public AuthenticatedPlayer authenticateAccessToken(String token) {
        Claims claims = verifiedClaims(token);
        PlayerId id = readPlayerId(claims);
        if (!(claims.get("role") instanceof List<?> roles)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }

        Set<String> authorities = new HashSet<>();
        for (Object role : roles) {
            boolean isAccessAuthority = role instanceof String name
                    && !name.isBlank()
                    && !PlayerRoleType.TEMPORARY.name().equals(name);
            if (!isAccessAuthority) {
                throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
            }
            authorities.add((String) role);
        }
        return new AuthenticatedPlayer(id, readUsername(claims), authorities);
    }

    public PlayerId verifyRefreshToken(String token) {
        Claims claims = verifiedClaims(token);
        if (claims.containsKey("role")) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        readUsername(claims);
        return readPlayerId(claims);
    }

    public AuthenticatedPlayer verifyPasswordResetToken(String token) {
        Claims claims = verifiedClaims(token);
        boolean isPasswordReset = List.of(PlayerRoleType.TEMPORARY.name()).equals(claims.get("role"));
        if (!isPasswordReset) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        return new AuthenticatedPlayer(readPlayerId(claims), readUsername(claims), Set.of());
    }

    private String readUsername(Claims claims) {
        if (!(claims.get(USERNAME) instanceof String username) || username.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        return username;
    }

    private Claims verifiedClaims(String token) {
        Claims claims;
        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(KEY)
                    .requireIssuer(ISS)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException exception) {
            throw new BusinessException(ErrorCode.EXPIRED_ACCESS_TOKEN, HttpStatus.UNAUTHORIZED);
        } catch (SecurityException | MalformedJwtException e) {
            throw new BusinessException(ErrorCode.TAMPERED_TOKEN_SIGNATURE, HttpStatus.UNAUTHORIZED);
        } catch (JwtException | IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        if (claims.getExpiration() == null) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        return claims;
    }

    private PlayerId readPlayerId(Claims claims) {
        String audience = claims.getAudience();
        if (audience == null) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
        try {
            return new PlayerId(UUID.fromString(audience));
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, HttpStatus.UNAUTHORIZED);
        }
    }

    public boolean checkExpire(Claims claims) {
        try {
            return !claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException exception) {
            LOGGER.info("만료된 JWT 토큰");
            return false;
        }
    }

    public boolean isValidatedToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder().setSigningKey(KEY).build().parseClaimsJws(token);

            return !claims.getBody().getExpiration().before(new Date());
        } catch (ExpiredJwtException exception) {
            LOGGER.info("만료된 JWT 토큰");
            return false;
        } catch (IllegalArgumentException exception) {
            LOGGER.info("잘못된 JWT 토큰");
            return false;
        } catch (SecurityException | MalformedJwtException e) {
            LOGGER.info("잘못된 JWT 서명");
            return false;
        } catch (RuntimeException exception) {
            LOGGER.info("valid token error");
            return false;
        }
    }

    public String resolveToken(HttpServletRequest httpServletRequest) {
        String authorization = httpServletRequest.getHeader("Authorization");
        if (authorization == null) {
            throw new BusinessException(ErrorCode.EMPTY_TOKEN_PROVIDED, HttpStatus.UNAUTHORIZED);
        } else if (authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        } else {
            return authorization;
        }
    }
}
