package org.example.apprrhh.politicaVacaciones.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "politicas_vacaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaVacaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_politica")
    private Long idPoliticaVacacion;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(nullable = false, unique = true)
    private String nombre;

    @NotNull(message = "Los días anuales no pueden ser nulos")
    @Min(value = 6, message = "Mínimo 6 días anuales requeridos")
    @Max(value = 30, message = "Máximo 30 días anuales permitidos")
    @Column(name = "dias_anuales", nullable = false)
    private Integer diasAnuales;

    @NotBlank(message = "Las reglas JSON no pueden estar vacías")
    @Column(name = "reglas_json", nullable = false, columnDefinition = "TEXT")
    private String reglasJson;
}