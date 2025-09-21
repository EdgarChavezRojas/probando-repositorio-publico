package org.example.apprrhh.auth.domain;

import java.util.Optional;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken t);
    Optional<RefreshToken> findByJwtToken(String jwtToken);
    void deactivateAllForUser(Long usuarioId);
    void deleteExpiredTokens();
}
