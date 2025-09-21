package org.example.apprrhh.marcacion.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "marcacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marcacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMarc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMarcacion tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrigenMarcacion origen;
}