package org.example.apprrhh.empleado.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.empleado.application.EmpleadoAuditListener;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.example.apprrhh.sucursal.domain.Sucursal;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "empleados")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(EmpleadoAuditListener.class)
public class Empleado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmpleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sucursal", nullable = false)
    private Sucursal sucursal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_departamento", nullable = false)
    private Departamento departamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_puesto", nullable = false)
    private Puesto puesto;

    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contrato> contratos;

    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SolicitudVacaciones> solicitudVacaciones;

    @Column(nullable = false, unique = true)
    private String nroDoc;

    @Column(nullable = false)
    private String tipoDoc;

    @Column(nullable = false)
    private LocalDate fechaNac;

    private String genero;

    @Column(nullable = false)
    private String numeroTelefono;

    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEmpleado estado;

    @OneToOne(mappedBy = "jefe")
    private Departamento departamentoJefatura;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmpleadoGrupo> empleadoGrupos;
}