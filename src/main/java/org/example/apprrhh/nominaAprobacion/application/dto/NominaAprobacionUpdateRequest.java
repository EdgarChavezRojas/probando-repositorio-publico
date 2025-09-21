package org.example.apprrhh.nominaAprobacion.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NominaAprobacionUpdateRequest(@NotNull(message = "La decisión es obligatoria")
                                            String decision,
                                            @Size(max = 500, message = "El comentario no puede superar 500 caracteres")
                                            String comentario) {
}
