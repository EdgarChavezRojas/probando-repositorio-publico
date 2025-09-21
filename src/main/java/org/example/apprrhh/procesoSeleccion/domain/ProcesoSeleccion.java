package org.example.apprrhh.procesoSeleccion.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.vacante.domain.Vacante;
import org.example.apprrhh.candidato.domain.Candidato;
@Entity
@Table(name = "proceso_seleccion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcesoSeleccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProceso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vacante", nullable = false)
    private Vacante vacante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_candidato", nullable = false)
    private Candidato candidato;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoProceso estado;

    private Double puntajeTotal;

    @Column(length = 500)
    private String observaciones;
}