package org.example.apprrhh.parametroAntiguedad.application.dto;

import java.time.LocalDate;

public record ParametroAntiguedadDTO(Long idParam,
                                     LocalDate vigenciaDesde,
                                     LocalDate vigenciaHasta,
                                     Integer aniosDesde,
                                     Integer aniosHasta,
                                     Double porcentaje) {
}
