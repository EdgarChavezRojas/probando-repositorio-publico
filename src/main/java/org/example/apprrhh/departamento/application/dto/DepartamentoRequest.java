package org.example.apprrhh.departamento.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartamentoRequest(@NotBlank @Size(max = 100) String nombre,
                                  @NotBlank @Size(max = 255) String descripcion,
                                  Long idJefe ) {
}
