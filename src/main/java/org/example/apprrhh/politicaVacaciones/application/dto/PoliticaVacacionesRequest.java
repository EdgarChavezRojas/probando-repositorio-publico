package org.example.apprrhh.politicaVacaciones.application.dto;

import jakarta.validation.constraints.*;

public record PoliticaVacacionesRequest(@NotBlank @Size(min = 3, max = 100) String nombre,
                                        @NotNull @Min(6) @Max(30) Integer diasAnuales,
                                        @NotBlank String reglasJson) {
}
