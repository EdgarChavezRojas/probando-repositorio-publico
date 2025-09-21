package org.example.apprrhh.okr.application.dto;

public record OKRDTO(Long idOkr,
                     Long idEvaluacion,
                     String objetivo,
                     String kpi,
                     Double meta,
                     Double resultado,
                     String comentario) {
}
