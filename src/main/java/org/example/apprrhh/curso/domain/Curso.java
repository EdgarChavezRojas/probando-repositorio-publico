package org.example.apprrhh.curso.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "cursos", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"titulo", "proveedor"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Long idCurso;

    @NotBlank(message = "El título no puede estar vacío")
    @Size(min = 3, max = 200, message = "El título debe tener entre 3 y 200 caracteres")
    @Column(nullable = false)
    private String titulo;

    @NotBlank(message = "El proveedor no puede estar vacío")
    @Size(min = 2, max = 100, message = "El proveedor debe tener entre 2 y 100 caracteres")
    @Column(nullable = false)
    private String proveedor;

    @NotBlank(message = "La categoría no puede estar vacía")
    @Size(min = 2, max = 50, message = "La categoría debe tener entre 2 y 50 caracteres")
    @Column(nullable = false)
    private String categoria;

    @NotNull(message = "La duración no puede ser nula")
    @Min(value = 1, message = "La duración mínima es 1 hora")
    @Max(value = 500, message = "La duración máxima es 500 horas")
    @Column(name = "duracion_h", nullable = false)
    private Integer duracionHoras;
}