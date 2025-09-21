package org.example.apprrhh.tipoIngreso.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "tipo_ingreso")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoIngreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipoIng;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private Boolean esHoraExtra;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal factor;
}