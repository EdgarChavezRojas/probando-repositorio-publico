package org.example.apprrhh.curriculumEmpleado.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;

@Entity
@Table(name = "curriculum_empleado",
       indexes = {
           @Index(name = "idx_cv_emp_empleado_activo", columnList = "id_empleado, activo"),
           @Index(name = "uk_cv_emp_hash", columnList = "id_empleado, hash_sha256")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurriculumEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cv_emp")
    private Long idCvEmp;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false, length = 255)
    private String rutaArchivo;

    @Lob
    private String textoExtraido;

    @Column(nullable = false)
    private LocalDate fechaCarga;

    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false)
    private Boolean activo;

    @Column(nullable = false)
    private Long fileSizeBytes;

    @Column(length = 64, nullable = false)
    private String hashSha256;
}