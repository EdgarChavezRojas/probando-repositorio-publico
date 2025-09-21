package org.example.apprrhh.capacitacion.application.dto;

import java.time.LocalDate;

public record CapacitacionDTO(Long idCapacitacion,
                              Long idEmpleado,
                              String nroDocEmpleado,
                              Long idCurso,
                              String tituloCurso,
                              LocalDate fecha,
                              Double resultado,
                              Boolean certificado) {
}
