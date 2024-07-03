package org.codequistify.master.authn.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface SpringDataJpaPlayerAuthenticationRepository extends Repository<PlayerAuthenticationEntity, Long> {
    Optional<PlayerAuthenticationEntity> findByPlayerId(UUID playerId);

    @Query(
            """
            SELECT a
            FROM PlayerAuthenticationEntity a
            LEFT JOIN FETCH a.localCredential
            LEFT JOIN FETCH a.oauthCredential
            LEFT JOIN FETCH a.roles
            WHERE a.username = :username
            """)
    Optional<PlayerAuthenticationEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    Optional<PlayerAuthenticationEntity> findByOauthCredentialProviderAndOauthCredentialProviderSubject(
            String provider, String providerSubject);

    PlayerAuthenticationEntity save(PlayerAuthenticationEntity authentication);

    void delete(PlayerAuthenticationEntity authentication);
}
