package org.example.apprrhh.auth.adapters.out.db;

import org.example.apprrhh.auth.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByJwtToken(String jwtToken);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.activo = false WHERE rt.usuarioId = :usuarioId")
    void deactivateAllForUser(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiracion < :now")
    void deleteExpiredTokens(@Param("now") Instant now);

    default void deleteExpiredTokens() {
        deleteExpiredTokens(Instant.now());
    }
}
