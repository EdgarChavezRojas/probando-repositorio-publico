package org.example.apprrhh.cv.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CvRequest(@NotNull Long idCandidato,
                        @NotBlank @Size(max = 255) String rutaArchivo) {
}
