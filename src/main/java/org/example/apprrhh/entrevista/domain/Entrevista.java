package org.example.apprrhh.entrevista.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;

import java.time.LocalDateTime;

@Entity
@Table(name = "entrevista")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entrevista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEntrevista;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_proceso", nullable = false)
    private ProcesoSeleccion proceso;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 100)
    private String entrevistador;

    @Column
    private Integer puntaje; // 0 - 100

    @Column(length = 500)
    private String comentarios;
}