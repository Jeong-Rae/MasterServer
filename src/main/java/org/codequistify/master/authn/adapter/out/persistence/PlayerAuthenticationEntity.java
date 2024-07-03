package org.codequistify.master.authn.adapter.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.codequistify.master.player.adapter.out.persistence.PlayerEntity;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "player_authentication")
@Getter(AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerAuthenticationEntity {
    enum Method {
        POL,
        OAUTH
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private PlayerEntity player;

    @OneToOne(
            mappedBy = "authentication",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private LocalCredentialEntity localCredential;

    @OneToOne(
            mappedBy = "authentication",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private OAuthCredentialEntity oauthCredential;

    @Column(nullable = false, unique = true)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Method method;

    @ElementCollection
    @CollectionTable(name = "player_authentication_roles", joinColumns = @JoinColumn(name = "player_authentication_id"))
    private List<String> roles = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(length = 32)
    private byte[] refreshTokenHash;

    PlayerAuthenticationEntity(
            PlayerEntity player,
            String username,
            Method method,
            LocalCredentialEntity localCredential,
            OAuthCredentialEntity oauthCredential,
            List<String> roles) {
        this.player = player;
        this.username = username;
        this.method = method;
        this.roles.addAll(roles);
        this.localCredential = localCredential;
        this.oauthCredential = oauthCredential;
        if (localCredential != null) {
            localCredential.attachTo(this);
        }
        if (oauthCredential != null) {
            oauthCredential.attachTo(this);
        }
    }

    void updateRefreshTokenHash(byte[] hash) {
        refreshTokenHash = hash;
    }
}
