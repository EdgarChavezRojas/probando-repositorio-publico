package org.example.apprrhh.tipoSalida.application.dto;

public record TipoSalidaDTO(
        Long idTipoSalida,
        String nombre,
        String descripcion,
        Boolean goceHaberes
) {
}
