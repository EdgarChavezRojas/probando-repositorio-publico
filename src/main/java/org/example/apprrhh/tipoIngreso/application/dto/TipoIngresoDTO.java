package org.example.apprrhh.tipoIngreso.application.dto;

import java.math.BigDecimal;

public record TipoIngresoDTO(Long idTipoIng,
                             String nombre,
                             String descripcion,
                             Boolean esHoraExtra,
                             BigDecimal factor) {
}
