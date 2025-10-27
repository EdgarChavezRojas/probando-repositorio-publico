package org.example.apprrhh.auth.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.auth.domain.RefreshToken;
import org.example.apprrhh.auth.domain.RefreshTokenRepository;
import org.example.apprrhh.auth.domain.Role;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

import io.jsonwebtoken.Claims;


@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public String createAndStoreJwtForUser(Long userId, String email, Role role) {
        log.info("=== CREANDO Y ALMACENANDO TOKEN PARA USUARIO ===");
        log.info("Usuario ID: {}", userId);
        log.info("Email: {}", email);
        log.info("Role: {}", role);

        // Desactivar tokens anteriores del usuario
        log.info("Desactivando tokens anteriores para usuario: {}", userId);
        deactivateAllForUser(userId);

        // Calcular expiración una sola vez
        Instant now = Instant.now();
        Instant expiration = now.plus(jwtService.ttl);
        log.info("Creando registro en BD:");
        log.info("- Usuario ID: {}", userId);
        log.info("- Fecha actual: {}", now);
        log.info("- Expiración BD/JWT: {}", expiration);

        // Generar nuevo JWT con la misma expiración
        String jwtToken = jwtService.generateToken(email, role, expiration);
        log.info("Token JWT generado: {}...", jwtToken.substring(0, Math.min(jwtToken.length(), 50)));


        // Almacenar en base de datos
        RefreshToken tokenRecord = RefreshToken.builder()
                .jwtToken(jwtToken)
                .usuarioId(userId)
                .expiracion(expiration)
                .activo(true)
                .build();

        RefreshToken saved = refreshTokenRepository.save(tokenRecord);
        log.info("Token almacenado en BD con ID: {}", saved.getId());
        log.info("Token almacenado - Expiración: {}", saved.getExpiracion());
        log.info("Token almacenado - Activo: {}", saved.getActivo());

        log.info("=== FIN CREACIÓN Y ALMACENAMIENTO TOKEN ===");
        return jwtToken;
    }

    @Transactional
    public void deactivateAllForUser(Long userId) {
        refreshTokenRepository.deactivateAllForUser(userId);
        log.debug("Todos los tokens desactivados para usuario: {}", userId);
    }

    private Optional<RefreshToken> findValidToken(String jwtToken) {
        return refreshTokenRepository.findByJwtToken(jwtToken)
                .filter(token -> Boolean.TRUE.equals(token.getActivo()) && token.getExpiracion().isAfter(Instant.now()));
    }

    private void logTokenInfo(RefreshToken token, String jwtToken) {
        log.info("Token encontrado: ID={}, activo={}, expiracion={}", token.getId(), token.getActivo(), token.getExpiracion());
        boolean activo = Boolean.TRUE.equals(token.getActivo());
        boolean noExpirado = token.getExpiracion().isAfter(Instant.now());
        log.info("¿Activo?: {} | ¿No expirado?: {}", activo, noExpirado);
        boolean isExpired = token.getExpiracion().isBefore(Instant.now());
        log.info("- Está expirado (BD): {}", isExpired);
        try {
            Claims claims = jwtService.parse(jwtToken);
            log.info("Claims del JWT:");
            log.info("- Subject: {}", claims.getSubject());
            log.info("- Issued At: {}", claims.getIssuedAt());
            log.info("- Expires At (JWT): {}", claims.getExpiration());
            log.info("- Es diferente la expiración BD vs JWT: {}",
                !token.getExpiracion().equals(claims.getExpiration().toInstant()));
        } catch (Exception e) {
            log.error("Error al parsear JWT: ", e);
        }
    }

    public boolean isTokenValid(String jwtToken) {
        log.info("Validando token en BD: {}", jwtToken != null ? jwtToken.substring(0, Math.min(jwtToken.length(), 50)) : "null");
        return findValidToken(jwtToken).isPresent();
    }

    @Transactional
    public void deactivateToken(String jwtToken) {
        refreshTokenRepository.findByJwtToken(jwtToken)
                .ifPresent(token -> {
                    token.setActivo(false);
                    refreshTokenRepository.save(token);
                    log.debug("Token desactivado: {}", token.getId());
                });
    }

    @Transactional
    public Optional<RefreshToken> getByToken(String jwtToken) {
        log.info("=== BUSCANDO TOKEN EN BD ===");
        log.info("Token a buscar: {}", jwtToken.substring(0, Math.min(jwtToken.length(), 50)));
        Optional<RefreshToken> result = refreshTokenRepository.findByJwtToken(jwtToken);
        result.ifPresent(token -> logTokenInfo(token, jwtToken));
        if (result.isEmpty()) {
            log.warn("Token NO encontrado en BD");
        }
        log.info("=== FIN BÚSQUEDA TOKEN EN BD ===");
        return result;
    }
    @Transactional
    public RefreshToken save(RefreshToken token) {
        return refreshTokenRepository.save(token);
    }
}
