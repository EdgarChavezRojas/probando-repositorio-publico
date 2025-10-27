package org.example.apprrhh.auth.application.dto;

import org.example.apprrhh.auth.adapters.out.security.IssuedAfterStore;
import org.example.apprrhh.auth.application.RefreshTokenService;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

public record JwtValidatorFacade(Environment env, RefreshTokenService refreshTokenService,
                                  IssuedAfterStore issuedAfterStore) implements OAuth2TokenValidator<Jwt> {
    private static final String TOKEN_INVALID_ERROR = "invalid_token";

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        long leewaySeconds = Long.parseLong(env.getProperty("security.jwt.leeway-seconds", "10"));
        Instant now = Instant.now();

        OAuth2TokenValidatorResult result;
        result = validarAudience(jwt);
        if (result.hasErrors()) return result;
        result = validarIssuer(jwt);
        if (result.hasErrors()) return result;
        result = validarExpiracion(jwt, now, leewaySeconds);
        if (result.hasErrors()) return result;
        result = validarNotBefore(jwt, now, leewaySeconds);
        if (result.hasErrors()) return result;
        result = validarIssuedAt(jwt, now, leewaySeconds);
        if (result.hasErrors()) return result;
        result = validarSubject(jwt);
        if (result.hasErrors()) return result;
        result = validarTokenActivo(jwt);
        if (result.hasErrors()) return result;
        result = validarIssuedAfter(jwt);
        if (result.hasErrors()) return result;
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarAudience(Jwt jwt) {
        String expectedAudience = env.getProperty("security.jwt.audience", "APPRRHH-Client");
        if (jwt.getAudience() == null || !jwt.getAudience().contains(expectedAudience)) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(TOKEN_INVALID_ERROR, "Audience inválido", null)
            );
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarIssuer(Jwt jwt) {
        String expectedIssuer = env.getProperty("security.jwt.issuer", "APPRRHH-System");
        String actualIssuer = jwt.getClaimAsString("iss");
        if (!expectedIssuer.equals(actualIssuer)) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(TOKEN_INVALID_ERROR, "Issuer inválido", null)
            );
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarExpiracion(Jwt jwt, Instant now, long leewaySeconds) {
        Instant expiresAt = jwt.getExpiresAt();
        if (expiresAt != null) {
            Instant expirationWithLeeway = expiresAt.plusSeconds(leewaySeconds);
            if (now.isAfter(expirationWithLeeway)) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(TOKEN_INVALID_ERROR, "El token ha expirado", null)
                );
            }
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarNotBefore(Jwt jwt, Instant now, long leewaySeconds) {
        if (jwt.getNotBefore() != null) {
            Instant notBeforeWithLeeway = jwt.getNotBefore().minusSeconds(leewaySeconds);
            if (now.isBefore(notBeforeWithLeeway)) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(TOKEN_INVALID_ERROR, "Token no válido aún", null)
                );
            }
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarIssuedAt(Jwt jwt, Instant now, long leewaySeconds) {
        Instant issuedAt = jwt.getIssuedAt();
        if (issuedAt != null) {
            Instant issuedAtWithLeeway = issuedAt.minusSeconds(leewaySeconds);
            if (now.isBefore(issuedAtWithLeeway)) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(TOKEN_INVALID_ERROR, "Token emitido en el futuro", null)
                );
            }
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarSubject(Jwt jwt) {
        if (jwt.getSubject() == null || jwt.getSubject().trim().isEmpty()) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(TOKEN_INVALID_ERROR, "Subject requerido", null)
            );
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarTokenActivo(Jwt jwt) {
        String tokenValue = jwt.getTokenValue();
        if (!refreshTokenService.isTokenValid(tokenValue)) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(TOKEN_INVALID_ERROR, "Token inactivo o no encontrado en la base de datos", null)
            );
        }
        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult validarIssuedAfter(Jwt jwt) {
        String sub = jwt.getSubject();
        Instant thr = issuedAfterStore.get(sub);
        Instant issuedAt = jwt.getIssuedAt();
        if (thr != null && issuedAt != null && issuedAt.isBefore(thr)) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(TOKEN_INVALID_ERROR, "Token emitido antes del último login/logout", null)
            );
        }
        return OAuth2TokenValidatorResult.success();
    }
}