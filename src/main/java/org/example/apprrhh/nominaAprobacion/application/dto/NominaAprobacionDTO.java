package org.example.apprrhh.nominaAprobacion.application.dto;

import java.time.LocalDateTime;

public record NominaAprobacionDTO(Long idAprob,
                                  Long idNomina,
                                  Long idPaso,
                                  Long idUsuario,
                                  String decision,
                                  LocalDateTime fecha,
                                  String comentario) {
}
