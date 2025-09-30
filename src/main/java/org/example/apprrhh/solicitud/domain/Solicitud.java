package org.example.apprrhh.solicitud.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.solicitud.application.SolicitudAuditListener;

import java.time.LocalDate;


@Entity
@Table(name = "solicitud",
       indexes = {
           @Index(name = "idx_sol_id_empleado", columnList = "id_empleado"),
           @Index(name = "idx_sol_estado", columnList = "estado"),
           @Index(name = "idx_sol_tipo", columnList = "tipo"),
           @Index(name = "idx_sol_fecha", columnList = "fecha_solicitud")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@EntityListeners(SolicitudAuditListener.class)
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long idSolicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoSolicitud tipo;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDate fechaSolicitud;

    private LocalDate desde;
    private LocalDate hasta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoSolicitud estado;

    @Column(nullable = false, length = 500)
    private String motivo;
}