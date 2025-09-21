package org.example.apprrhh.reglasHorasExtra.application.dto;

public record CalculoHorasExtraDTO(Integer minutosExtra,
                                   Double factorAplicado,
                                   Double pagoExtra,
                                   ReglaHorasExtraDTO reglaAplicada) {
}
