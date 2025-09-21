package org.example.apprrhh.reglaAsistencia.application.dto;

public record ReglaAsistenciaDTO(Long idRegla,
                                 Integer toleranciaMin,
                                 String descTardiaFormulaJson,
                                 String descFaltaFormulaJson,
                                 String politicaAusenciaJson) {
}
