package org.example.apprrhh.curriculumEmpleadoEmbedding.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.shared.config.PGVectorType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;


@Entity
@Table(name = "curriculum_empleado_embedding",
       indexes = {
           @Index(name = "idx_cv_embed_modelo", columnList = "modelo"),
           @Index(name = "uk_cv_embed_cv_model", columnList = "id_cv_emp, modelo", unique = true)
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CurriculumEmpleadoEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCurriculumEmpleadoEmbedding;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cv_emp", nullable = false)
    private CurriculumEmpleado curriculumEmpleado;

    @Type(value = PGVectorType.class)
    @Column(columnDefinition = "vector(768)", nullable = false)
    private float[] vector;

    @Column(nullable = false)
    private Integer dim;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Column( length = 64, nullable = false)
    private String cvHashSha256;
}