package org.example.apprrhh.okr.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;

@Entity
@Table(name = "okr")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OKR {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_okr")
    private Long idOkr;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_evaluacion", nullable = false)
    private EvaluacionDesempeno evaluacion;

    @NotBlank
    @Size(max = 255)
    private String objetivo;

    @NotBlank
    @Size(max = 255)
    private String kpi;

    @NotNull
    private Double meta;

    private Double resultado;

    @Size(max = 500)
    private String comentario;
}