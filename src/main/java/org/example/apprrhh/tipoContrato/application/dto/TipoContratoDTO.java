package org.example.apprrhh.tipoContrato.application.dto;

public record TipoContratoDTO(Long idTipoContrato,
                              String nombre,
                              String descripcion,
                              String regimen,
                              Integer duracionMeses) {
}
