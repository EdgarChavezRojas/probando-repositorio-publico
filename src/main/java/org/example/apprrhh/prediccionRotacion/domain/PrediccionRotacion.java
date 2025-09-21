package org.example.apprrhh.prediccionRotacion.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.modeloIA.domain.ModeloIA;

import java.time.LocalDateTime;

@Entity
@Table(name = "prediccion_rotacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrediccionRotacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pred")
    private Long idPred;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modelo", nullable = false)
    private ModeloIA modeloIA;

    @NotNull
    @DecimalMin(value = "0.0", message = "La probabilidad no puede ser menor a 0")
    @DecimalMax(value = "1.0", message = "La probabilidad no puede ser mayor a 1")
    private Double probabilidad;

    @NotNull
    private LocalDateTime fechaPred;

    @NotBlank(message = "El campo explicabilidad_json no puede estar vacío")
    @Column(columnDefinition = "TEXT")
    private String explicabilidadJson;
}