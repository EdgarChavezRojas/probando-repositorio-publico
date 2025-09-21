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

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        // 1. Convertir scopes estándar (para OAuth2)
        Set<GrantedAuthority> authorities = new HashSet<>(scopeConverter.convert(jwt));

        // 2. Añadir roles personalizados (para JWT tradicional)
        if (jwt.hasClaim("roles")) {
            authorities.addAll(extractRoles(jwt));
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
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toSet());
    }
}
