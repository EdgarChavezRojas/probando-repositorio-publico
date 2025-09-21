package org.example.apprrhh.candidato.application.dto;

import jakarta.validation.constraints.*;

public record CandidatoRequest(@NotBlank @Size(min = 2, max = 50) String nombre,
                               @NotBlank @Size(min = 2, max = 50) String apellido,
                               @NotBlank @Email @Size(max = 100) String email,
                               @NotBlank @Pattern(regexp = "^[+]?[0-9]{10,15}$") String telefono,
                               @NotBlank @Size(min = 2, max = 50) String fuente) {
}
