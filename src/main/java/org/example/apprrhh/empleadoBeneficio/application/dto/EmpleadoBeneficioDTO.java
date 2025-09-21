package org.example.apprrhh.empleadoBeneficio.application.dto;

import java.time.LocalDate;

public record EmpleadoBeneficioDTO(Long idEmpleado,
                                   Long idBeneficio,
                                   LocalDate fechaInicio,
                                   LocalDate fechaFin) {
}
