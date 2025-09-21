package org.example.apprrhh.tipoEgreso.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_egreso")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoEgreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipoEg;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;
}