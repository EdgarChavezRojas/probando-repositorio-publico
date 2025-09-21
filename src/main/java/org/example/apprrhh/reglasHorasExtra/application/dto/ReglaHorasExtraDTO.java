package org.example.apprrhh.reglasHorasExtra.application.dto;

public record ReglaHorasExtraDTO( Long idHorasExtra,
                                  String diaTipo,
                                  Integer umbralMin,
                                  Double factor,
                                  Integer maxMinDiario) {
}
