package org.example.apprrhh.entrevista.application.dto;

import java.time.LocalDateTime;

public record EntrevistaDTO(Long idEntrevista,
                            Long idProceso,
                            LocalDateTime fecha,
                            String entrevistador,
                            Integer puntaje,
                            String comentarios) {
}
