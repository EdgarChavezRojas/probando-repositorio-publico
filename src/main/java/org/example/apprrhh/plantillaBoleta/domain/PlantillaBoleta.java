package org.example.apprrhh.plantillaBoleta.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "plantilla_boleta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantillaBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plantilla_boleta")
    private Long idPlantillaBoleta;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Lob
    @Column(name = "estructura_json", nullable = false)
    private String estructuraJson; // JSON que define layout/campos
}