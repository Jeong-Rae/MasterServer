package org.codequistify.master.authn.domain;

import java.util.List;
import java.util.Objects;
import org.codequistify.master.player.domain.PlayerId;

public final class PlayerAuthentication {
    private static final List<String> DEFAULT_ROLES =
            List.of(PlayerRoleType.PLAYER.getRole(), PlayerAccessType.BASIC_PROBLEMS_ACCESS.getPermission());

    private final PlayerId playerId;
    private final OAuthCredential oauthCredential;
    private final List<String> roles;
    private LocalCredential localCredential;

    private PlayerAuthentication(
            PlayerId playerId, OAuthCredential oauthCredential, LocalCredential localCredential, List<String> roles) {
        if (oauthCredential == null && localCredential == null) {
            throw new IllegalArgumentException("인증 수단이 하나 이상 필요합니다.");
        }

        this.playerId = Objects.requireNonNull(playerId);
        this.oauthCredential = oauthCredential;
        this.localCredential = localCredential;
        this.roles = List.copyOf(roles);
    }

    public PlayerId playerId() {
        return playerId;
    }

    public List<String> roles() {
        return roles;
    }

    public boolean hasLocalCredential() {
        return localCredential != null;
    }

    public boolean hasOAuthCredential() {
        return oauthCredential != null;
    }

    public OAuthCredential oauthCredential() {
        if (oauthCredential == null) {
            throw new IllegalStateException("OAuth 자격 증명이 없습니다.");
        }
        return oauthCredential;
    }

    public LocalCredential localCredential() {
        if (localCredential == null) {
            throw new IllegalStateException("로컬 자격 증명이 없습니다.");
        }
        return localCredential;
    }

    public static PlayerAuthentication registerLocal(
            PlayerId playerId, String verifiedEmail, Password password, PasswordEncoder passwordEncoder) {
        return new PlayerAuthentication(
                playerId, null, new LocalCredential(verifiedEmail, password.encode(passwordEncoder)), DEFAULT_ROLES);
    }

    public static PlayerAuthentication registerOAuth(PlayerId playerId, OAuthCredential verifiedIdentity) {
        return new PlayerAuthentication(playerId, Objects.requireNonNull(verifiedIdentity), null, DEFAULT_ROLES);
    }

    public static PlayerAuthentication restore(
            PlayerId playerId,
            String username,
            HashedPassword hashedPassword,
            OAuthCredential oauthCredential,
            List<String> roles) {
        LocalCredential localCredential = hashedPassword == null ? null : new LocalCredential(username, hashedPassword);
        return new PlayerAuthentication(playerId, oauthCredential, localCredential, roles);
    }

    public boolean matchesOAuth(OAuthCredential verifiedIdentity) {
        return oauthCredential != null && oauthCredential.equals(verifiedIdentity);
    }

    public boolean matchesLocal(String email, String password, PasswordEncoder passwordEncoder) {
        return localCredential != null
                && localCredential.hasEmail(email)
                && localCredential.matchesPassword(password, passwordEncoder);
    }

    public void addLocalCredential(
            OAuthCredential verifiedIdentity, String verifiedEmail, HashedPassword hashedPassword) {
        if (!matchesOAuth(verifiedIdentity)) {
            throw new IllegalArgumentException("등록된 OAuth 계정의 확인이 필요합니다.");
        }
        if (localCredential != null) {
            throw new IllegalStateException("로컬 자격 증명이 이미 있습니다.");
        }
        localCredential = new LocalCredential(verifiedEmail, hashedPassword);
    }

    public boolean changePassword(String currentPassword, String newPassword, PasswordEncoder passwordEncoder) {
        if (localCredential == null || !localCredential.matchesPassword(currentPassword, passwordEncoder)) {
            return false;
        }
        localCredential.replacePasswordHash(new HashedPassword(passwordEncoder.encode(newPassword)));
        return true;
    }

    public boolean resetPassword(String verifiedEmail, String newPassword, PasswordEncoder passwordEncoder) {
        if (localCredential == null || !localCredential.hasEmail(verifiedEmail)) {
            return false;
        }
        localCredential.replacePasswordHash(new HashedPassword(passwordEncoder.encode(newPassword)));
        return true;
    }
}
