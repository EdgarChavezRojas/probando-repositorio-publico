package org.example.apprrhh.cvEmbedding.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.shared.config.PGVectorType;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "cv_embedding",
       indexes = {
           @Index(name = "idx_cvembed_modelo", columnList = "modelo"),
           @Index(name = "uk_cvembed_cv_model", columnList = "id_cv, modelo", unique = true)
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CvEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_embedding")
    private Long idEmbedding;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cv", nullable = false)
    private Cv cv;

    @Type(value = PGVectorType.class)
    @Column(columnDefinition = "vector(768)", nullable = false)
    private float[] vector;

    @Column(name = "dim", nullable = false)
    private Integer dim;

    @Column(name = "modelo", nullable = false, length = 100)
    private String modelo;

    @Column(length = 64, nullable = false)
    private String cvHashSha256;
}