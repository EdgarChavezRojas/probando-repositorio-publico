package org.example.apprrhh.reglaAsistencia.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "regla_asistencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReglaAsistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRegla;

    @Column(nullable = false)
    private Integer toleranciaMin;

    @Lob
    @Column(name = "desc_tardia_formula_json")
    private String descTardiaFormulaJson;

    @Lob
    @Column(name = "desc_falta_formula_json")
    private String descFaltaFormulaJson;

    @Lob
    @Column(name = "politica_ausencia_json")
    private String politicaAusenciaJson;

}