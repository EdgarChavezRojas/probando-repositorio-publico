package org.example.apprrhh.jobDescription.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.jdEmbedding.domain.JdEmbedding;
import org.example.apprrhh.vacante.domain.Vacante;
import java.time.LocalDate;

@Entity
@Table(name = "job_description")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jd")
    private Long idJobDescription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vacante", nullable = false, unique = true)
    private Vacante vacante;

    @Lob
    private String texto;

    @Column(nullable = false)
    private LocalDate fecha;

    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private java.util.List<JdEmbedding> embeddings = new java.util.ArrayList<>();
}