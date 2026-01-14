package org.example.apprrhh.departamento.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departamento")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_departamento")
    private Long idDepartamento;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_jefe")
    private Empleado jefe;

    @OneToMany(mappedBy = "departamento", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Empleado> empleados = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean estado = true;
}