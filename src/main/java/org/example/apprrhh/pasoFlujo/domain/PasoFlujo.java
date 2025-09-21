package org.example.apprrhh.pasoFlujo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;

@Entity
@Table(name = "paso_flujo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasoFlujo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paso")
    private Long idPaso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_flujo", nullable = false)
    private FlujoAprobacion flujoAprobacion;

    @NotNull(message = "El orden no puede ser nulo")
    @Min(value = 1, message = "El orden debe ser mayor o igual a 1")
    @Column(nullable = false)
    private Integer orden;

    @NotBlank(message = "El rol aprobador no puede estar vacío")
    @Column(name = "rol_aprobador", nullable = false, length = 100)
    private String rolAprobador;
}