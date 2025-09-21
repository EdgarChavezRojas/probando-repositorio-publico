package org.example.apprrhh.recomendacionCurso.application.dto;

import java.time.LocalDate;

public record RecomendacionCursoDTO(Long idRec,
                                    Long idEmpleado,
                                    Long idCurso,
                                    String nombreCurso,
                                    Integer duracionHoras,
                                    Double score,
                                    LocalDate fecha,
                                    Long idModelo,
                                    Boolean aceptada) {
}
