package org.example.apprrhh.evaluacionDesempeno.application.dto;



public record ConsolidadoEvaluacionDTO( Long idEmpleado,
                                        String nroDoc,
                                        Double promedioPuntaje,
                                        Long totalEvaluaciones,
                                        String ultimoComentario ) {
}
