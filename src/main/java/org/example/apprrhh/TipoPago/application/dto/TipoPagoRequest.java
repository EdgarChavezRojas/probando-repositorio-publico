package org.example.apprrhh.TipoPago.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoPagoRequest(@NotBlank(message = "El nombre no puede estar vacío")
                              @Size(min = 3, max = 30, message = "El nombre debe tener entre 3 y 20 caracteres")
                              String nombre,

                              @NotBlank(message = "La descripción no puede estar vacía")
                              @Size(max = 255, message = "La descripción no puede exceder los 255 caracteres")
                              String descripcion) {
}
