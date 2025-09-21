package org.example.apprrhh.empleadoFeature.application.dto;

import java.time.LocalDateTime;

public record EmpleadoFeatureDTO(Long idEmpleado,
                                 Long idFeature,
                                 String valorJson,
                                 LocalDateTime ts) {
}
