package org.example.apprrhh.auth.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name="refresh_token")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, columnDefinition = "TEXT")
    private String jwtToken; // JWT que funciona como refresh token

    @Column(nullable=false)
    private Long usuarioId;

    @Column(nullable=false)
    private Instant expiracion;

    private Boolean activo;

    @Column(name = "creado_en", nullable = true)
    private Instant creadoEn;

    @PrePersist
    public void prePersist() {
        if (creadoEn == null) {
            creadoEn = Instant.now();
        }
    }
}
