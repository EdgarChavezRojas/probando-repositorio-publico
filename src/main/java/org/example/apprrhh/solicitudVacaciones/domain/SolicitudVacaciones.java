package org.example.apprrhh.solicitudVacaciones.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "solicitud_vacaciones",
       indexes = {
           @Index(name = "idx_solvac_id_empleado", columnList = "id_empleado"),
           @Index(name = "idx_solvac_estado", columnList = "estado"),
           @Index(name = "idx_solvac_desde_hasta", columnList = "desde,hasta")
       })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class SolicitudVacaciones  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long idSolicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate desde;

    @Column(nullable = false)
    private LocalDate hasta;

    @Column(nullable = false)
    private Integer diasHabiles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitudVacaciones estado;

    @Column(name = "aprobado_por")
    private Long aprobadoPor;

    @Column(nullable = false, updatable = false, columnDefinition = "timestamp with time zone default now()")
    private LocalDateTime ts;
}