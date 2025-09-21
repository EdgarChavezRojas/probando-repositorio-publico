package org.example.apprrhh.tipoSalida.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_salida")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoSalida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipoSalida;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private Boolean goceHaberes;
}