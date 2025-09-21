package org.example.apprrhh.plantillaBoleta.application.dto;

import java.util.List;

public record EstructuraBoleta(List<String> cabecera,
                               List<Columna> detalle) {
}
