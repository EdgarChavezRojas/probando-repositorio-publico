package org.example.apprrhh.justificacion.application.dto;

import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.TipoJustificacion;

public record JustificacionDTO(Long idJust,
                               Long idEmpleado,
                               Long idMarc,
                               Long idJornada,
                               TipoJustificacion tipo,
                               String motivo,
                               EstadoJustificacion estado,
                               Long aprobadoPor) {
}
