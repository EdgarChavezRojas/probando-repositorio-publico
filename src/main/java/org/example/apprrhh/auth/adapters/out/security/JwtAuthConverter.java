package org.example.apprrhh.auth.adapters.out.security;


import lombok.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();
    private static final String ROLE = "ROLE_";
    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        // 1. Convertir scopes estándar (para OAuth2)
        Set<GrantedAuthority> authorities = new HashSet<>(scopeConverter.convert(jwt));

        // 2. Añadir roles personalizados (para JWT tradicional)
        // Soporte para both "roles" (lista) y "role" (singular)
        if (jwt.hasClaim("roles")) {
            authorities.addAll(extractRoles(jwt));
        } else if (jwt.hasClaim("role")) {
            authorities.addAll(extractSingleRole(jwt));
        }

        // 3. Determinar el principal (email para OAuth2, username para JWT)
        String principal = jwt.getClaim("email") != null ?
                jwt.getClaim("email") :
                jwt.getSubject();

        return new JwtAuthenticationToken(jwt, authorities, principal);
    }

    private Collection<? extends GrantedAuthority> extractRoles(Jwt jwt) {
        List<String> roles = jwt.getClaim("roles");
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(ROLE + role))
                .collect(Collectors.toSet());
    }

    // Nuevo: soportar claim singular "role" que puede venir como String o como lista de uno
    private Collection<? extends GrantedAuthority> extractSingleRole(Jwt jwt) {
        Object raw = jwt.getClaim("role");
        return switch (raw) {
            case null -> List.of();
            case String s -> List.of(new SimpleGrantedAuthority(ROLE + s));
            case List<?> list when !list.isEmpty() -> list.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(role -> new SimpleGrantedAuthority(ROLE + role))
                    .collect(Collectors.toSet());
            default ->
                // fallback
                    List.of();
        };
    }
}
