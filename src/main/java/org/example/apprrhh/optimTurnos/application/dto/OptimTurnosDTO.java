package org.example.apprrhh.optimTurnos.application.dto;

import java.time.LocalDateTime;

public record OptimTurnosDTO(Long idOpt,
                             String periodo,
                             String parametrosJson,
                             String resultadoJson,
                             Long idModelo,
                             LocalDateTime ts) {
}
