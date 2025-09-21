package org.example.apprrhh.capacitacion.application.dto;

public record ConsolidadoCapacitacionDTO(Long idEmpleado,
                                         String nombreEmpleado,
                                         Long totalCursos,
                                         Long cursosCertificados,
                                         Double promedioResultados) {
}
