package org.example.apprrhh.modeloIA.application.dto;

import org.example.apprrhh.modeloIA.domain.TipoModelo;

public record ModeloIAEstadisticasDTO(TipoModelo tipo,
                                      Long totalModelos,
                                      Double promedioAccuracy,
                                      Double promedioF1) {
}
