package org.example.apprrhh.notificacion.application.dto;

import jakarta.validation.constraints.*;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;

public record EnviarNotificacionRequest(@NotNull Long idEmpleado,
                                        @NotNull CanalNotificacion canal,
                                        @Size(max = 120) String titulo,
                                        @NotBlank @Size(max = 1000) String mensaje,
                                        @Size(max = 4000) String dataJson) {
}
