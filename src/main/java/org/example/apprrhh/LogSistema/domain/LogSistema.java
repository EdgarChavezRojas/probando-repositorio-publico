package org.example.apprrhh.LogSistema.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "log_sistema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogSistema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Long id;

    @NotNull
    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @NotBlank
    @Column(name = "nivel", length = 10, nullable = false)
    private String nivel; // ERROR, WARN, INFO

    @NotBlank
    @Column(name = "modulo", length = 60, nullable = false)
    private String modulo; // Ej: "Planilla", "Asistencia"

    @NotBlank
    @Column(name = "mensaje", columnDefinition = "TEXT", nullable = false)
    private String mensaje;

    @Column(name = "stacktrace", columnDefinition = "TEXT")
    private String stacktrace;

    @Column(name = "usuario_afectado", length = 120)
    private String usuarioAfectedado;

    @Column(name = "endpoint", length = 200)
    private String endpoint;

    @Column(name = "request_id", length = 100)
    private String requestId; // Para correlacionar logs
}
