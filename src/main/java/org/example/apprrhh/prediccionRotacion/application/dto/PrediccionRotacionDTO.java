package org.example.apprrhh.prediccionRotacion.application.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record PrediccionRotacionDTO(Long idPred,
                                    Long idEmpleado,
                                    String nroDocEmpleado,
                                    Long idModelo,
                                    String nombreModelo,
                                    Double probabilidad,
                                    LocalDateTime fechaPred,
                                    Map<String, Object> explicabilidad) {
}
