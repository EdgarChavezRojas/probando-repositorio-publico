package org.example.apprrhh.cv.application.dto;

import java.time.LocalDate;

public record CvDTO(Long idCv,
                    Long idCandidato,
                    String rutaArchivo,
                    String textoExtraido,
                    LocalDate fechaCarga,
                    Integer version,
                    Boolean activo,
                    Long fileSizeBytes,
                    String hashSha256,
                    String nombreArchivo,
                    String contenidoPdfBase64) {
}
