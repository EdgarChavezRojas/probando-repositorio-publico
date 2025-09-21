package org.example.apprrhh.reglasHorasExtra.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "reglas_horas_extra")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReglaHorasExtra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_regla_hex")
    private Long idHorasExtra;

    @NotBlank(message = "El tipo de día no puede estar vacío")
    @Size(min = 3, max = 20, message = "El tipo de día debe tener entre 3 y 20 caracteres")
    @Column(name = "dia_tipo", nullable = false, unique = true)
    private String diaTipo;

    @NotNull(message = "El umbral mínimo no puede ser nulo")
    @Min(value = 0, message = "El umbral mínimo no puede ser negativo")
    @Column(name = "umbral_min", nullable = false)
    private Integer umbralMin;

    @NotNull(message = "El factor no puede ser nulo")
    @DecimalMin(value = "1.0", inclusive = false, message = "El factor debe ser mayor a 1.0")
    @Column(nullable = false)
    private Double factor;

    @NotNull(message = "El máximo diario no puede ser nulo")
    @Min(value = 1, message = "El máximo diario debe ser al menos 1 minuto")
    @Column(name = "max_min_diario", nullable = false)
    private Integer maxMinDiario;
}