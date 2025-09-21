package org.example.apprrhh.calendarioLaboral.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "calendario_laboral")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CalendarioLaboral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCalendario;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String zonaHoraria;

    @Column(nullable = false)
    private LocalDate vigenteDesde;

    @Column(nullable = false)
    private LocalDate vigenteHasta;

}