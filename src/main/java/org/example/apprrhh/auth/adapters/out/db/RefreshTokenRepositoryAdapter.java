package org.example.apprrhh.auth.adapters.out.db;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.domain.RefreshToken;
import org.example.apprrhh.auth.domain.RefreshTokenRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {
    private final RefreshTokenJpaRepository jpa;

    @Override
    public RefreshToken save(RefreshToken t){
        jpa.save(t);
        return t;
    }

    @Override
    public Optional<RefreshToken> findByJwtToken(String jwtToken){
        return jpa.findByJwtToken(jwtToken);
    }


    @Override
    public void deactivateAllForUser(Long usuarioId){
        jpa.deactivateAllForUser(usuarioId);
    }

    @Override
    public void deleteExpiredTokens() {
        jpa.deleteExpiredTokens();
    }
}
