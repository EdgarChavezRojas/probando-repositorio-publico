package org.example.apprrhh.justificacion.domain;


import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.example.apprrhh.marcacion.domain.Marcacion;

@Entity
@Table(name = "justificacion")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Justificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idJust;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_marc")
    private Marcacion marcacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_jornada")
    private JornadaDiaria jornada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoJustificacion tipo;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoJustificacion estado;

    @Column(name = "aprobado_por")
    private Long aprobadoPor;
}