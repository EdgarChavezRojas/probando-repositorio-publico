package org.example.apprrhh.auth.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.application.dto.LoginResponse;
import org.example.apprrhh.auth.domain.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Oauth2Service {
    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenService refreshTokenService;

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse handleOAuth2Login(OAuth2User oauthUser) {
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");

        Usuario user = usuarioRepository.findByEmail(email)
                .orElseGet(() -> registerOAuth2User(email, name));

        // Generar JWT con duración de 7 días y almacenarlo
        String jwtToken = refreshTokenService.createAndStoreJwtForUser(
                user.getIdUsuario(), user.getEmail(), user.getRole());

        return LoginResponse.bearer(jwtToken);
    }

    private Usuario registerOAuth2User(String email, String name) {
        Usuario newUser = Usuario.builder()
                .email(email)
                .username(name)
                .role(Role.USER)
                .activo(true)
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .creadoEn(Instant.now())
                .provider(AuthProvider.OAUTH2)
                .build();

        return usuarioRepository.save(newUser);
    }
}
