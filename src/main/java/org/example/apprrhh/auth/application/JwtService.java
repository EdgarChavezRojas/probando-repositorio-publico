package org.example.apprrhh.auth.application;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.auth.domain.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;



@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {
    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;

    @Value("${security.jwt.ttl:P7D}")
    Duration ttl;

    @Value("${security.jwt.issuer:APPRRHH-System}")
    private String issuer;

    @Value("${security.jwt.audience:APPRRHH-Client}")
    private String audience;

    @Value("${security.jwt.nbf-offset-seconds:1}")
    private long nbfOffsetSeconds;

    @Value("${security.jwt.leeway-seconds:10}")
    private long leewaySeconds;

    public String generateToken(String email, Role role, Instant expiration) {
        Instant now = Instant.now();
        Instant notBefore = now.plusSeconds(nbfOffsetSeconds); // NBF: token no válido antes de este momento

        log.info("=== GENERANDO JWT TOKEN (expiración personalizada) ===");
        log.info("Email: {}", email);
        log.info("Role: {}", role);
        log.info("Fecha actual (now): {}", now);
        log.info("Fecha de expiración recibida: {}", expiration);
        log.info("Not Before (nbf): {}", notBefore);
        log.info("Issuer (iss): {}", issuer);
        log.info("Audience (aud): {}", audience);

        String token = Jwts.builder()
                .header().add("typ", "JWT").and()
                .subject(email)
                .issuer(issuer)
                .audience().add(audience).and()
                .issuedAt(Date.from(now))
                .notBefore(Date.from(notBefore))
                .claim("role", role)
                .expiration(Date.from(expiration))
                .signWith(privateKey)
                .compact();

        // Verificar el token generado parseándolo
        try {
            Claims claims = parse(token);
            log.info("Claims generados: subject={}, expiration={}, issuer={}, audience={}, notBefore={}",
                    claims.getSubject(), claims.getExpiration(), claims.getIssuer(),
                    claims.getAudience(), claims.getNotBefore());
        } catch (Exception e) {
            log.error("Error al parsear el token generado", e);
        }
        return token;
    }

    public Claims parse(String token) {
        JwtParser parser = Jwts.parser()
                .verifyWith(publicKey)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .clockSkewSeconds(leewaySeconds)
                .build();
        return parser.parseSignedClaims(token).getPayload();
    }

    public String getEmailFromToken(String token) {
        Claims claims = parse(token);
        return claims.getSubject();
    }

}
