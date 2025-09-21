package org.example.apprrhh.curso.application.dto;

import jakarta.validation.constraints.*;

public record CursoRequest(@NotBlank @Size(min = 3, max = 200) String titulo,
                           @NotBlank @Size(min = 2, max = 100) String proveedor,
                           @NotBlank @Size(min = 2, max = 50) String categoria,
                           @NotNull @Min(1) @Max(500) Integer duracionHoras) {
}
