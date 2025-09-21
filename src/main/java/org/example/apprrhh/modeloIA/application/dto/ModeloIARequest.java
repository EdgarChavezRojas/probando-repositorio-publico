package org.example.apprrhh.modeloIA.application.dto;

import jakarta.validation.constraints.*;
import org.example.apprrhh.modeloIA.domain.TipoModelo;

import java.time.LocalDateTime;
import java.util.Map;

public record ModeloIARequest (@NotBlank(message = "El nombre del modelo es obligatorio")
String nombre,

@NotBlank(message = "La versión es obligatoria")
String version,

@NotBlank(message = "El tipo de modelo es obligatorio (CLASIFICACION, RANKING, etc.)")
String tipo,

@NotNull(message = "La fecha de entrenamiento no puede ser nula")
LocalDateTime fechaEntrenamiento,

@NotNull(message = "Las métricas no pueden ser nulas")
Map<String, Object> metricas) {
}
