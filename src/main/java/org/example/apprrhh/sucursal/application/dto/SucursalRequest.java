package org.example.apprrhh.sucursal.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SucursalRequest(@NotBlank @Size(min = 3, max = 100) String nombre,
                              @NotBlank @Size(min = 5, max = 200) String direccion,
                              @NotBlank @Size(min = 2, max = 100) String ciudad,
                              @NotBlank @Size(min = 2, max = 100) String pais,
                              @NotNull Boolean estado) {
}
