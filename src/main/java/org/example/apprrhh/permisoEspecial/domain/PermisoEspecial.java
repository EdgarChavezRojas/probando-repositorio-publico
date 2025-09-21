package org.example.apprrhh.permisoEspecial.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "permiso_especial")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermisoEspecial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPermEsp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(nullable = false)
    private LocalDate desde;

    @Column(nullable = false)
    private LocalDate hasta;

    @Column(name = "ventana_inicio")
    private LocalTime ventanaInicio;

    @Column(name = "ventana_fin")
    private LocalTime ventanaFin;

    @ElementCollection
    @CollectionTable(name = "permiso_especial_dias", joinColumns = @JoinColumn(name = "id_perm_esp"))
    @Column(name = "dia")
    private List<Integer> diasSemana; // 0 = lunes, 6 = domingo

    @Column(nullable = false)
    private boolean goceHaberes;

    @Column(name = "aprobado_por")
    private Long aprobadoPor; // FK a usuario
}