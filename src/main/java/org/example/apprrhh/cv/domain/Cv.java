package org.example.apprrhh.cv.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cv",
       indexes = {
           @Index(name = "idx_cv_cand_activo", columnList = "id_candidato, activo"),
           @Index(name = "uk_cv_cand_hash", columnList = "id_candidato, hash_sha256")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cv {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cv")
    private Long idCv;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_candidato", nullable = false)
    private Candidato candidato;

    @Column(name = "ruta_archivo", nullable = false, length = 255)
    private String rutaArchivo;

    @Lob
    @Column(name = "texto_extraido")
    private String textoExtraido;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDate fechaCarga;

    @Column(nullable = false)
    private Integer version;

    @Column(nullable = false)
    private Boolean activo;

    @Column(nullable = false)
    private Long fileSizeBytes;

    @Column(length = 64, nullable = false)
    private String hashSha256;

    @OneToMany(mappedBy = "cv", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CvEmbedding> embeddings = new ArrayList<>();

}