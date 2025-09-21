package org.example.apprrhh.auth.adapters.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.auth.application.AuthService;
import org.example.apprrhh.auth.application.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    @Operation(summary = "Autenticación OAuth2 exitosa", description = "Recibe el access_token de OAuth2 y retorna el JWT de la aplicación.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticación exitosa", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token inválido o expirado")
    })
    @GetMapping("/oauth-success")
    public LoginResponse oauthSuccess(@Parameter(description = "Access token de OAuth2", required = true) @RequestParam String access_token) {
        return auth.oauthSuccess(access_token);
    }

    @Operation(summary = "Login con usuario y contraseña", description = "Autenticación tradicional con email y password.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    @PostMapping("/login")
    public LoginResponse login(
            @Parameter(description = "Credenciales de login") @RequestBody(required = false) @Valid LoginRequest credentials,
            @Parameter(description = "Proveedor OAuth2 (opcional)") @RequestParam(required = false) String oauth_provider
    ) {
        if (oauth_provider != null) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Use /oauth2/authorization/{provider}");
        } else if (credentials != null) {
            return auth.login(credentials);
        }
        throw new BadCredentialsException("Se requiere credentials o provider OAuth2");
    }

    @Operation(summary = "Cerrar sesión", description = "Logout del usuario actual.")
    @ApiResponse(responseCode = "200", description = "Logout exitoso")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        String token = jwt.getTokenValue();
        auth.logout(token);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Obtener información del usuario autenticado", description = "Devuelve los datos del usuario autenticado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/me")
    public ResponseEntity<?> me(@Parameter(hidden = true) @AuthenticationPrincipal @Valid Object principal){
        if (principal instanceof Jwt jwt) {
            String username = jwt.getSubject();
            return ResponseEntity.ok(auth.me(username));
        } else if (principal instanceof org.springframework.security.core.userdetails.User u) {
            return ResponseEntity.ok(auth.me(u.getUsername()));
        } else if (principal instanceof String s) {
            return ResponseEntity.ok(auth.me(s));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Operation(summary = "Registro de usuario", description = "Permite registrar un nuevo usuario.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado", content = @Content(schema = @Schema(implementation = LoginResponse.class)))
    })
    @PostMapping("/signup")
    public ResponseEntity<LoginResponse> signup(@Parameter(description = "Datos de registro") @RequestBody @Valid SignupRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(auth.signup(request));
    }

    @Operation(summary = "Información de tiempo del servidor", description = "Devuelve información de tiempo útil para pruebas.")
    @GetMapping("/time-info")
    public Map<String, Object> getTimeInfo() {
        return Map.of(
                "serverTime", Instant.now().toString(),
                "jvmTime", Instant.now(),
                "systemDefaultZone", ZoneId.systemDefault().toString(),
                "jwtExampleExpiration",
                Instant.now().plus(7, ChronoUnit.DAYS).atZone(ZoneId.of("UTC")).toString()
        );
    }

    @Operation(summary = "Refrescar JWT", description = "Permite obtener un nuevo JWT usando un refresh token válido.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token refrescado", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
        @ApiResponse(responseCode = "401", description = "Refresh token inválido o expirado")
    })
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Parameter(description = "Refresh token") @RequestBody @Valid RefreshTokenRequest request) {

        return ResponseEntity.ok(auth.refresh(request));
    }


}
