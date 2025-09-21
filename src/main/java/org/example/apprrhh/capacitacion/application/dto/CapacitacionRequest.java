package org.example.apprrhh.capacitacion.application.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CapacitacionRequest(

        @NotNull(message = "El empleado es obligatorio")
        @Positive(message = "El ID de empleado debe ser positivo")
        Long idEmpleado,

        @NotNull(message = "El curso es obligatorio")
        @Positive(message = "El ID de curso debe ser positivo")
        Long idCurso,

        @NotNull(message = "La fecha no puede ser nula")
        @PastOrPresent(message = "La fecha no puede estar en el futuro")
        LocalDate fecha,

        @NotBlank(message = "El resultado no puede estar vacío")
        @Size(max = 50, message = "El resultado no puede exceder 50 caracteres")
        String resultado,

        @NotNull(message = "El campo certificado es obligatorio")
        Boolean certificado
) {}