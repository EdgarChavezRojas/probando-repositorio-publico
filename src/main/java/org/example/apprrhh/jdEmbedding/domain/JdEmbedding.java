package org.example.apprrhh.jdEmbedding.domain;

import org.example.apprrhh.jobDescription.domain.JobDescription;
import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.shared.config.PGVectorType;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "jd_embedding")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JdEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_embedding")
    private Long idEmbedding;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_jd", nullable = false)
    private JobDescription jobDescription;

    @Type(value = PGVectorType.class)
    @Column(columnDefinition = "vector(768)", nullable = false)
    private float[] vector;

    @Column(nullable = false)
    private Integer dim;

    @Column(nullable = false, length = 100)
    private String modelo;
}