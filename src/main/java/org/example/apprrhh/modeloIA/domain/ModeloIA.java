package org.example.apprrhh.modeloIA.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "modelo_ia")
@Data
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ModeloIA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modelo")
    private Long idModelo;

    @NotBlank(message = "El nombre del modelo es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "La versión es obligatoria")
    @Column(nullable = false, length = 50)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoModelo tipo;

    @NotNull(message = "La fecha de entrenamiento es obligatoria")
    private LocalDateTime fechaEntrenamiento;

    @Lob
    @Column(name = "metricas_json", columnDefinition = "TEXT", nullable = false)
    private String metricasJson;
}