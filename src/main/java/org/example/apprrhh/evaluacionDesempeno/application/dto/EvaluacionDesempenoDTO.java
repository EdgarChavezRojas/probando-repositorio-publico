package org.example.apprrhh.evaluacionDesempeno.application.dto;

public record EvaluacionDesempenoDTO(Long idEvaluacion,
                                     Long idEmpleado,
                                     String periodo,
                                     Double puntajeTotal,
                                     String comentarios) {
}
