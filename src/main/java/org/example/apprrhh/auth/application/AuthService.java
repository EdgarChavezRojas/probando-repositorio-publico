package org.example.apprrhh.auth.application;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.auth.adapters.out.security.IssuedAfterStore;
import org.example.apprrhh.auth.application.dto.*;
import org.example.apprrhh.auth.application.mapper.UsuarioMapper;
import org.example.apprrhh.auth.domain.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final IssuedAfterStore issuedAfterStore;

    @Transactional
    public LoginResponse login(LoginRequest req) {
        log.info("Login intento email={}", req.email());

        Authentication auth = null;
        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        } catch (Exception e) {
            log.error("e: ", e);
        }

        assert auth != null;
        UserDetails principal = (UserDetails) auth.getPrincipal();

        Usuario user = usuarioRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        if (user.getProvider() != AuthProvider.LOCAL) {
            throw new BadCredentialsException("Use OAuth2 para autenticarse");
        }

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        String jwtToken = refreshTokenService.createAndStoreJwtForUser(
                user.getIdUsuario(), user.getEmail(), user.getRole());
        Instant issuedAt = jwtService.parse(jwtToken).getIssuedAt().toInstant();
        issuedAfterStore.setNow(user.getEmail(), issuedAt);
        return LoginResponse.bearer(jwtToken);
    }

    public UserDTO me(String userEmail) {
        var u = usuarioRepository.findByEmail(userEmail).orElseThrow();
        return mapper.toDto(u);
    }

    @Transactional
    public LoginResponse signup(@Valid SignupRequest request) {
        Usuario newUser = Usuario.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .activo(true)
                .role(Role.USER)
                .provider(AuthProvider.LOCAL)
                .creadoEn(Instant.now())
                .build();

        Usuario user = usuarioRepository.save(newUser);

        String jwtToken = refreshTokenService.createAndStoreJwtForUser(
                user.getIdUsuario(), user.getEmail(), user.getRole());
        Instant issuedAt = jwtService.parse(jwtToken).getIssuedAt().toInstant();
        issuedAfterStore.setNow(user.getEmail(), issuedAt);
        return LoginResponse.bearer(jwtToken);
    }

    @Transactional
    public void logout(String token) {
        refreshTokenService.deactivateToken(token);
        String email = jwtService.getEmailFromToken(token);
        Instant issuedAt = jwtService.parse(token).getIssuedAt().toInstant();
        issuedAfterStore.setNow(email, issuedAt);
        log.info("Usuario {} deslogueado", email);
    }


    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        RefreshToken token = refreshTokenService.getByToken(refreshToken)
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido"));

        if (!Boolean.TRUE.equals(token.getActivo()) || token.getExpiracion().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expirado o inactivo");
        }

        Usuario user = usuarioRepository.findById(token.getUsuarioId())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        String newJwt = refreshTokenService.createAndStoreJwtForUser(
                user.getIdUsuario(), user.getEmail(), user.getRole());

        return LoginResponse.bearer(newJwt);
    }
    @Transactional
    public LoginResponse oauthSuccess(String accessToken) {
        var claims = jwtService.parse(accessToken);
        if (claims.getExpiration() == null || claims.getExpiration().toInstant().isBefore(Instant.now())) {
            throw new BadCredentialsException("Token expirado o sin expiración");
        }
        String email = claims.getSubject();
        usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado: %s".formatted(email)));
        return LoginResponse.bearer(accessToken);
    }


}
