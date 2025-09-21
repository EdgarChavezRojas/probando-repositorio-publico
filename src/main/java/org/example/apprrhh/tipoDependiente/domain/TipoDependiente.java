package org.example.apprrhh.tipoDependiente.domain;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipo_dependiente")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoDependiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipoDep;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;
}