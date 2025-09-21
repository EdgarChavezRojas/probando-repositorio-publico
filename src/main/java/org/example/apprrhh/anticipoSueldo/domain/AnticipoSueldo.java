package org.example.apprrhh.anticipoSueldo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "anticipo_sueldo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnticipoSueldo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_anticipo")
    private Long idAnticipo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @NotNull
    @Positive(message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    @Column(name = "fecha_solicitud", nullable = false, updatable = false)
    private LocalDate fechaSolicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_aprobacion", nullable = false, length = 20)
    private EstadoAnticipo estadoAprobacion;

    private LocalDate fechaPago;

    @Size(max = 255)
    private String observacion;
}