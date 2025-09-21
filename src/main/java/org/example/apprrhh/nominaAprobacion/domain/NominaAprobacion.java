package org.example.apprrhh.nominaAprobacion.domain;

import jakarta.persistence.*;
import lombok.*;

import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;


import java.time.LocalDateTime;

@Entity
@Table(name = "nomina_aprobacion",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_nomina", "id_paso"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NominaAprobacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aprob")
    private Long idAprob;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nomina", nullable = false)
    private Nomina nomina;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paso", nullable = false)
    private PasoFlujo paso;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private org.example.apprrhh.nominaAprobacion.domain.Decision decision;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(length = 500)
    private String comentario;

    public enum Decision {
        APROBADO, RECHAZADO
    }
}