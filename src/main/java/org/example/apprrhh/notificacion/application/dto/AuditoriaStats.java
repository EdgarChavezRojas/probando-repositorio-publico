package org.example.apprrhh.notificacion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Builder
@Data
public class AuditoriaStats {
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaConsulta;
    private long totalCreaciones;
    private long totalEnviosExitosos;
    private long totalEnviosFallidos;
    private long totalMarcadosLeidos;
    private long totalTokensRegistrados;
    private long totalTokensDesactivados;
    private double tasaExito;
}