package org.example.apprrhh.nominaAprobacion.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NominaAprobacionRequest(@NotNull(message = "La nómina es obligatoria")
                                      Long idNomina,

                                      @NotNull(message = "El paso es obligatorio")
                                      Long idPaso,

                                      @NotNull(message = "El usuario es obligatorio")
                                      Long idUsuario,

                                      @NotNull(message = "La decisión es obligatoria")
                                      String decision,

                                      @Size(max = 500, message = "El comentario no puede superar 500 caracteres")
                                      String comentario) {
}
