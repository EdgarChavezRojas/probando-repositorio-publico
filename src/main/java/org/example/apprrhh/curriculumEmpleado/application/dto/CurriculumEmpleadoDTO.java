package org.example.apprrhh.curriculumEmpleado.application.dto;

import java.time.LocalDate;

public record CurriculumEmpleadoDTO(Long idCvEmp,
                                    Long idEmpleado,
                                    String rutaArchivo,
                                    String textoExtraido,
                                    LocalDate fechaCarga,
                                    Integer version,
                                    Boolean activo,
                                    Long fileSizeBytes,
                                    String hashSha256,
                                    String pdfBase64) {
}
