package org.example.apprrhh.saldoVacaciones.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;

@Entity
@Table(name = "saldo_vacaciones")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaldoVacaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSaldoVacaciones;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_politica", nullable = false)
    private PoliticaVacaciones politica;

    @Column(nullable = false)
    private Integer anio;

    @Column(nullable = false)
    @Min(0)
    private Integer diasAsignados;

    @Column(nullable = false)
    @Min(0)
    private Integer diasTomados;

    @Transient
    private Integer diasSaldo;

    /**
     * Calcula y retorna los días de saldo disponibles.
     * El saldo es la diferencia entre días asignados y días tomados.
     * 
     * @return Días disponibles (asignados - tomados)
     */
    public Integer getDiasSaldo() {
        if (diasAsignados == null || diasTomados == null) {
            return 0;
        }
        return Math.max(0, diasAsignados - diasTomados);
    }

    /**
     * Establece el saldo (método para compatibilidad, aunque el saldo se calcula automáticamente).
     * 
     * @param diasSaldo Días de saldo (no se persiste, se calcula automáticamente)
     */
    public void setDiasSaldo(Integer diasSaldo) {
        this.diasSaldo = diasSaldo;
    }

}