package org.example.apprrhh.reglaAsistencia.application.dto;

import jakarta.validation.constraints.NotNull;

public record ReglaAsistenciaRequest(@NotNull Integer toleranciaMin,
                                     String descTardiaFormulaJson,
                                     String descFaltaFormulaJson,
                                     String politicaAusenciaJson) {
}
