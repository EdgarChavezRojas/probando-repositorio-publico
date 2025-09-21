package org.example.apprrhh.curriculumEmpleado.application.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CurriculumEmpleadoRequest(@NotNull(message = "El empleado es obligatorio")
                                        Long idEmpleado,

                                        @NotBlank(message = "La ruta del archivo no puede estar vacía")
                                        @Pattern(regexp = ".*\\.pdf$", message = "El archivo debe ser un PDF válido")
                                        String rutaArchivo,

                                        @Size(max = 10000, message = "El texto extraído no puede superar los 10000 caracteres")
                                        String textoExtraido,

                                        @NotNull(message = "La fecha de carga es obligatoria")
                                        @PastOrPresent(message = "La fecha de carga no puede ser futura")
                                        LocalDate fechaCarga) {
}
