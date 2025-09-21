package org.example.apprrhh.solicitudVacaciones.application.dto;

import java.time.LocalDate;

public record SolicitudVacacionesDTO(Long idSolicitud,
                                     Long idEmpleado,
                                     LocalDate desde,
                                     LocalDate hasta,
                                     Integer diasHabiles,
                                     String estado,
                                     Long aprobadoPor,
                                     String ts) {
}
