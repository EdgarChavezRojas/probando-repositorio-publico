package org.example.apprrhh.grupoPlanilla.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.sucursal.domain.Sucursal;

import java.util.*;

@Entity
@Table(
        name = "grupo_planilla"
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class GrupoPlanilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_grupo_planilla")
    private Long idGrupoPlanilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_sucursal", nullable = false)
    private Sucursal sucursal;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ciclo", nullable = false, length = 20)
    private TipoCiclo tipoCiclo;

    @Lob
    @Column(name = "reglas_json")
    private String reglasJson;

    @NotBlank
    @Column(nullable = false, length = 3)
    private String moneda;

    @OneToMany(mappedBy = "grupoPlanilla", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<EmpleadoGrupo> empleadoGrupos = new ArrayList<>();
}