package org.example.apprrhh.notificacion.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_token",
        indexes = {@Index(name="idx_token_empleado", columnList = "id_empleado, activo")})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeviceToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_device_token")
    private Long idDeviceToken;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false, unique = true, length = 255)
    private String token;

    @Column(length = 20) // ANDROID / IOS
    private String plataforma;

    @Column(nullable = false)
    private Boolean activo;

    @Column(name = "ts_registro", nullable = false)
    private LocalDateTime tsRegistro;
}