package org.example.apprrhh.feriado.application.dto;

import org.example.apprrhh.sucursal.application.dto.SucursalDTO;

import java.time.LocalDate;

public record FeriadoDTO(Long idFeriado,
                         String pais,
                         LocalDate fecha,
                         String descripcion,
                         SucursalDTO sucursal ) {
}
