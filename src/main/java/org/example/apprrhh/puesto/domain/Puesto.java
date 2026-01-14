package org.example.apprrhh.puesto.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "puesto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Puesto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPuesto;
    private String titulo;
    private String nivel;
    private Double salarioBase;
    private String descripcion;
    @Column(nullable = false)
    @Builder.Default
    private Boolean estado = true; // true=activo, false=inactivo

}
