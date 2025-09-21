package org.example.apprrhh.historialAntiguedadEmp.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.math.BigDecimal;

@Entity
@Table(name = "historial_antiguedad_emp")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialAntiguedadEmp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hist")
    private Long idHist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @PositiveOrZero(message = "Los años calculados no pueden ser negativos")
    @Column(name = "anios_calc", nullable = false)
    private Integer aniosCalc;

    @DecimalMin(value = "0.0", inclusive = false, message = "El porcentaje debe ser mayor a 0")
    @DecimalMax(value = "100.0", message = "El porcentaje no puede ser mayor a 100")
    @Column(name = "porcentaje_aplicado", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeAplicado;

    @NotBlank(message = "El período no puede estar vacío")
    @Size(max = 20, message = "El período no puede superar los 20 caracteres")
    @Column(nullable = false, length = 20)
    private String periodo;
}