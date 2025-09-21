package org.example.apprrhh.dependiente.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;

import java.time.LocalDate;

@Entity
@Table(name = "dependiente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dependiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dependiente")
    private Long idDependiente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_dep", nullable = false)
    private TipoDependiente tipoDependiente;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
    private String nombre;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe estar en el pasado")
    @Column(name = "fecha_nac", nullable = false)
    private LocalDate fechaNacimiento;

    @Size(max = 50, message = "El número de documento no puede exceder 50 caracteres")
    @Column(name = "nro_doc", unique = true)
    private String nroDoc;

    @NotNull(message = "Debe especificar si es beneficiario")
    private Boolean esBeneficiario;
}