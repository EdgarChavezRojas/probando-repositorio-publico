package org.example.apprrhh.nomina.domain;

// ajusta el package si difiere
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.nomina.application.NominaAuditListener;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
// ajusta el package si difiere

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "nomina"

)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@EntityListeners(NominaAuditListener.class)
public class Nomina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nomina")
    private Long idNomina;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_grupo", nullable = false)
    private GrupoPlanilla grupoPlanilla;

    @OneToMany(mappedBy = "nomina", fetch = FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = true)
    @Builder.Default
    List<BoletaPago> boletasPago = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_pago", nullable = false)
    private TipoPago tipoPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_plantilla_planilla", nullable = false)
    private PlantillaPlanilla plantillaPlanilla;

    @NotNull
    @Column(name = "periodo", nullable = false, length = 10)
    private String periodo;

    @NotNull
    @Column(name = "fecha_proceso", nullable = false)
    private LocalDate fechaProceso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoNomina estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_flujo_aprobacion")
    private FlujoAprobacion flujoAprobacion;

}