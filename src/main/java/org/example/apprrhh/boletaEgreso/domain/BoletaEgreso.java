package org.example.apprrhh.boletaEgreso.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;

import java.math.BigDecimal;

@Entity
@Table(name = "boleta_egreso")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoletaEgreso {

    @EmbeddedId
    private BoletaEgresoId idBoletaEgreso;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idBoleta")
    @JoinColumn(name = "id_boleta", nullable = false)
    private BoletaPago boletaPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEgreso")
    @JoinColumn(name = "id_egreso", nullable = false)
    private EgresoEmpleado egresoEmpleado;

    @NotNull
    @Positive
    private BigDecimal monto;
}