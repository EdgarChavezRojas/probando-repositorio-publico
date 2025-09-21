package org.example.apprrhh.plantillaPlanilla.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plantilla_planilla")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantillaPlanilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPlantillaPlanilla;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Lob
    @Column(name = "estructura_json", nullable = false)
    private String estructuraJson; // definición dinámica en JSON
}