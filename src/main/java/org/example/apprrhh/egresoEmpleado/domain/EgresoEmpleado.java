package org.example.apprrhh.egresoEmpleado.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.tipoEgreso.domain.TipoEgreso;


import java.math.BigDecimal;

@Entity
@Table(name = "egreso_empleado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EgresoEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_egreso")
    private Long idEgreso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_eg", nullable = false)
    private TipoEgreso tipoEgreso;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String periodo;

    @NotNull
    @Positive
    @Column(nullable = false)
    private BigDecimal monto;

    @Size(max = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEgreso estado;
}