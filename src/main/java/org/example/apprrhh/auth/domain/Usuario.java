package org.example.apprrhh.auth.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name="usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    @Column(nullable=false, unique=true, length=120)
    private String username;

    @Column(nullable=false, length=120)
    private String password;

    @Column(nullable=false, unique=true, length=180)
    private String email;

    private Boolean activo;

    @Enumerated(EnumType.STRING)
    private AuthProvider provider;

    private Instant creadoEn;

    @Enumerated(EnumType.STRING)
    private Role role;
    @OneToOne(mappedBy = "usuario")
    private Empleado empleado;
}
