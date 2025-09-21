package org.example.apprrhh.curso.application.dto;

public record CursoDTO(Long idCurso,
                       String titulo,
                       String proveedor,
                       String categoria,
                       Integer duracionHoras) {
}
