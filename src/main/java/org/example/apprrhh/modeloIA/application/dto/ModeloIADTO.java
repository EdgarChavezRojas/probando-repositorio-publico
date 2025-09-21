package org.example.apprrhh.modeloIA.application.dto;

import org.example.apprrhh.modeloIA.domain.TipoModelo;

import java.time.LocalDateTime;
import java.util.Map;

public record ModeloIADTO(Long idModelo,
                          String nombre,
                          String version,
                          TipoModelo tipo,
                          LocalDateTime fechaEntrenamiento,
                          Map<String, Object> metricas ) {
}
