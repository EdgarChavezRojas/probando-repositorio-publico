package org.example.apprrhh.feriado.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.sucursal.domain.Sucursal;

import java.time.LocalDate;

@Entity
@Table(name = "feriados", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"pais", "fecha"}),
        @UniqueConstraint(columnNames = {"id_sucursal", "fecha"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feriado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_feriado")
    private Long idFeriado;

    @Size(max = 100, message = "El país no puede exceder 100 caracteres")
    private String pais;

    @NotNull(message = "La fecha no puede ser nula")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotBlank(message = "La descripción no puede estar vacía")
    @Size(max = 200, message = "La descripción no puede exceder 200 caracteres")
    @Column(nullable = false)
    private String descripcion;


    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sucursal")
    private Sucursal sucursal;


}