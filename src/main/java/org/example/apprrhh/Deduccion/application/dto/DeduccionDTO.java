package org.example.apprrhh.Deduccion.application.dto;

public record DeduccionDTO(Long idDeduccion,
                           String nombre,
                           String tipo,
                           Double porcentaje,
                           Double montoFijo) {
}
