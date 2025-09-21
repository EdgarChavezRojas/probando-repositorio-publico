package org.example.apprrhh.analisisSentimiento.application.dto;

import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;

import java.time.LocalDateTime;

public record AnalisisSentimientoDTO(Long idSent,
                                     Long idEmpleado,
                                     OrigenSentimiento origen,
                                     String texto,
                                     Double score,
                                     LocalDateTime ts) {
}
