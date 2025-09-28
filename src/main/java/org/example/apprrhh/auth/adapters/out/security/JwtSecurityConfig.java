package org.example.apprrhh.auth.adapters.out.security;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.auth.adapters.out.db.UsuarioRepositoryAdapter;
import org.example.apprrhh.auth.application.RefreshTokenService;
import org.example.apprrhh.auth.domain.Usuario;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.*;
@Slf4j
@Component
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
public class JwtSecurityConfig {
    private final JwtAuthConverter jwtAuthConverter;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final IssuedAfterStore issuedAfterStore;
    private final RefreshTokenService refreshTokenService;
    private final Environment env;

    @Bean
    public PasswordEncoder passwordEncoder() { return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(); }


    @Bean
    public UserDetailsService userDetailsService(UsuarioRepositoryAdapter users){
        return email -> users.findByEmail(email)
                .map(JwtSecurityConfig::toUserDetails)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));
    }

    private static UserDetails toUserDetails(Usuario u){
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (u.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()));
        }
        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .authorities(authorities)
                .disabled(Boolean.FALSE.equals(u.getActivo()))
                .build();
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectProvider<ClientRegistrationRepository> clientRepos) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; " +
                                "script-src 'self' 'unsafe-inline'; " +
                                "style-src 'self' 'unsafe-inline'; " +
                                "img-src 'self' data:; " +
                                "connect-src 'self'; " +
                                "font-src 'self';"
                        ))
                        .referrerPolicy(ref -> ref.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN))
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                        .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).preload(true))
                );

        // Requerir HTTPS si security.require-ssl=true
        boolean requireSsl = env.getProperty("security.require-ssl", Boolean.class, false);
        if (requireSsl) {
            http.requiresChannel(channel -> channel.anyRequest().requiresSecure());
        }

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/actuator/health",
                                "/actuator/info",
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/webjars/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthConverter))
                );

        // Configurar oauth2Login solo si existe un repositorio de registros de cliente
        if (clientRepos.getIfAvailable() != null) {
            http.oauth2Login(oauth2 -> oauth2
                    .successHandler(oAuth2SuccessHandler)
                    .authorizationEndpoint(authorization -> authorization
                            .baseUri("/api/auth/oauth2/authorization")
                    )
                    .redirectionEndpoint(redirection -> redirection
                            .baseUri("/login/oauth2/code/google")
                    )
            );
        }

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoderLocal(RSAPublicKey publicKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey).build();

        // Default validator de expiración, issuer, etc.
        OAuth2TokenValidator<Jwt> defaultValidator = JwtValidators.createDefault();

        // Validador personalizado que verifica si el token está activo en la BD
        OAuth2TokenValidator<Jwt> customValidator = jwt -> {
            try {
                String tokenValue = jwt.getTokenValue();
                log.info("Validando token JWT: {}", tokenValue != null ? tokenValue.substring(0, Math.min(tokenValue.length(), 50)) : "null");
                if (!refreshTokenService.isTokenValid(tokenValue)) {
                    log.warn("Token inactivo o no encontrado en la base de datos");
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "Token inactivo o no encontrado en la base de datos", null)
                    );
                }

                String sub = jwt.getSubject();
                Instant thr = issuedAfterStore.get(sub);
                if (thr != null && jwt.getIssuedAt() != null && jwt.getIssuedAt().isBefore(thr)) {
                    log.warn("Token emitido antes del último login/logout. issuedAt={}, threshold={}", jwt.getIssuedAt(), thr);
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "Token emitido antes del último login/logout", null)
                    );
                }
                if (jwt.getExpiresAt() != null && Instant.now().isAfter(jwt.getExpiresAt())) {
                    log.warn("El token ha expirado. expiresAt={}, now={}", jwt.getExpiresAt(), Instant.now());
                    return OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "El token ha expirado", null)
                    );
                }
            } catch (Exception e) {
                log.error("Error al validar token: {}", e.getMessage());
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Error al validar token: " + e.getMessage(), null)
                );
            }
            log.info("Token JWT válido");
            return OAuth2TokenValidatorResult.success();
        };

        OAuth2TokenValidator<Jwt> validator =
                new DelegatingOAuth2TokenValidator<>(defaultValidator, customValidator);

        decoder.setJwtValidator(validator);
        return decoder;
    }

    @Bean
    public JwtEncoder jwtEncoderLocal(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        com.nimbusds.jose.jwk.RSAKey jwk = new com.nimbusds.jose.jwk.RSAKey.Builder(publicKey).privateKey(privateKey).build();
        com.nimbusds.jose.jwk.source.JWKSource<com.nimbusds.jose.proc.SecurityContext> jwks =
                (jwkSelector, context) -> List.of(jwk);
        return new NimbusJwtEncoder(jwks);
    }
}
