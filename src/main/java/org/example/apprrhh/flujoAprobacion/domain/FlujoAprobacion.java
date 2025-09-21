package org.example.apprrhh.flujoAprobacion.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "flujo_aprobacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlujoAprobacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_flujo")
    private Long idFlujoAprobacion;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo;
}