package org.example.apprrhh.Deduccion.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "deducciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Deduccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDeduccion;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    private String nombre;

    @NotBlank(message = "El tipo no puede estar vacío")
    @Size(min = 2, max = 30, message = "El tipo debe tener entre 2 y 30 caracteres")
    private String tipo;

    @PositiveOrZero(message = "El porcentaje debe ser positivo o cero")
    private Double porcentaje;

    @PositiveOrZero(message = "El monto fijo debe ser positivo o cero")
    private Double montoFijo;
}