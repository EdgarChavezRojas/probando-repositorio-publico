package org.example.apprrhh.boletaPago.domain;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(
        name = "boleta_pago",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_boleta_nomina_empleado", columnNames = {"id_nomina", "id_empleado"})
        },
        indexes = {
                @Index(name = "idx_boleta_nomina", columnList = "id_nomina"),
                @Index(name = "idx_boleta_empleado", columnList = "id_empleado")
        }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BoletaPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_boleta")
    private Long idBoletaPago;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nomina", nullable = false)
    private Nomina nomina;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_plantilla_boleta", nullable = false)
    private PlantillaBoleta plantillaBoleta;
    @OneToMany(mappedBy = "boletaPago", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<BoletaDeduccion> boletasDeduccion = new ArrayList<>();
    @NotNull
    @Column(name = "salario_base", nullable = false)
    private Double salarioBase;

    @Column(name = "horas_extras", nullable = false)
    private Double horasExtras;

    @Column(name = "bonos", nullable = false)
    private Double bonos;

    @Column(name = "deducciones", nullable = false)
    private Double deducciones;

    @Column(name = "neto", nullable = false)
    private Double neto;

}