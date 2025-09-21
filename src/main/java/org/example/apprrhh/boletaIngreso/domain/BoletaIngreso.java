package org.example.apprrhh.boletaIngreso.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;

import java.math.BigDecimal;

@Entity
@Table(name = "boleta_ingreso")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoletaIngreso {

    @EmbeddedId
    private BoletaIngresoId idBoletaIngreso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("boletaId")
    @JoinColumn(name = "id_boleta", nullable = false)
    private BoletaPago boletaPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("ingresoId")
    @JoinColumn(name = "id_ingreso", nullable = false)
    private IngresoEmpleado ingresoEmpleado;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;
}