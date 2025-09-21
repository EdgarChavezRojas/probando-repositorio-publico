package org.example.apprrhh.optimTurnos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.modeloIA.domain.ModeloIA;

import java.time.LocalDateTime;

@Entity
@Table(name = "optim_turnos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OptimTurnos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opt")
    private Long idOpt;

    @Column(nullable = false, length = 20)
    private String periodo; // Ej: "2025-09", "2025-Q1"

    @Lob
    @Column(name = "parametros_json", nullable = false, columnDefinition = "TEXT")
    private String parametrosJson; // Restricciones/preferencias

    @Lob
    @Column(name = "resultado_json", nullable = false, columnDefinition = "TEXT")
    private String resultadoJson; // Solución asignada

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modelo", nullable = false)
    private ModeloIA modelo;

    @Column(nullable = false)
    private LocalDateTime ts;
}