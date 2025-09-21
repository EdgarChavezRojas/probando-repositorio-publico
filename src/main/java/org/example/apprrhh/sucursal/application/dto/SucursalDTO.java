package org.example.apprrhh.sucursal.application.dto;

public record SucursalDTO(Long idSucursal,
                          String nombre,
                          String direccion,
                          String ciudad,
                          String pais,
                          Boolean estado) {
}
