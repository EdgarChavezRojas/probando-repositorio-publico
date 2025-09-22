package org.example.apprrhh.LogSistema.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogSistemaDTO {
    private Long id;
    private LocalDateTime fecha;
    private String nivel;
    private String modulo;
    private String mensaje;
    private String stacktrace;
    private String usuarioAfectedado;
    private String endpoint;
    private String requestId;
}

