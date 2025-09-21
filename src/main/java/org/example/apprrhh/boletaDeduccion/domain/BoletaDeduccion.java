package org.example.apprrhh.boletaDeduccion.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.boletaPago.domain.BoletaPago;

@Entity
@Table(name = "boleta_deduccion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoletaDeduccion {

    @EmbeddedId
    private BoletaDeduccionId idBoletaDeduccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idBoleta")
    @JoinColumn(name = "id_boleta", nullable = false)
    private BoletaPago boletaPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idDeduccion")
    @JoinColumn(name = "id_deduccion", nullable = false)
    private Deduccion deduccion;

    @PositiveOrZero
    @Column(nullable = false)
    private Double monto;
}