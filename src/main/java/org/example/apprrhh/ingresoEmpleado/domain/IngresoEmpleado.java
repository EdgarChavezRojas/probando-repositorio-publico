package org.example.apprrhh.ingresoEmpleado.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.tipoIngreso.domain.TipoIngreso;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ingreso_empleado",
        uniqueConstraints = @UniqueConstraint(name="uk_ingreso_empleado_periodo_tipo",
                columnNames = {"id_empleado","id_tipo_ing","periodo"}))
@Data @Builder
@NoArgsConstructor @AllArgsConstructor
public class IngresoEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingreso")
    private Long idIngreso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_ing", nullable = false)
    private TipoIngreso tipoIngreso;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "cantidad_horas")
    private Integer cantidadHoras;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    /** Formato: YYYY-MM */
    @Column(nullable = false, length = 7)
    private String periodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoIngreso estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aprobado_por")
    private Usuario aprobadoPor;

    // Si existe relación con boletas:
    @OneToMany(mappedBy = "ingresoEmpleado", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BoletaIngreso> boletas = new ArrayList<>();
}