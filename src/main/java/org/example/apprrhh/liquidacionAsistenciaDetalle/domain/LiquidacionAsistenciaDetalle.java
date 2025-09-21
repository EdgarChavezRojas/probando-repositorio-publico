package org.example.apprrhh.liquidacionAsistenciaDetalle.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;

@Entity
@Table(name = "liquidacion_asistencia_detalle")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiquidacionAsistenciaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLiquidacionAsistenciaDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_liq", nullable = false)
    private LiquidacionAsistencia liquidacionAsistencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private Integer tardanzaMin;

    @Column(nullable = false)
    private Double descuentoMonto;

    @Column(nullable = false)
    private Integer extraMin;

    @Column(nullable = false)
    private Double extraMonto;

    @Column(nullable = false)
    private Integer toleranciaAplicada;
}