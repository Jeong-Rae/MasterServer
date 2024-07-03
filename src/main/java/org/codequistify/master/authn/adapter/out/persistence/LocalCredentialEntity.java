package org.codequistify.master.authn.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "local_credential")
@Getter(AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LocalCredentialEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_authentication_id")
    private PlayerAuthenticationEntity authentication;

    @Column(nullable = false)
    private String hashedPassword;

    LocalCredentialEntity(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    void attachTo(PlayerAuthenticationEntity authentication) {
        this.authentication = authentication;
    }

    void updatePasswordHash(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
}
