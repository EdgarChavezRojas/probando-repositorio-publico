package org.example.apprrhh.asientoContable.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;

import java.math.BigDecimal;

@Entity
@Table(name = "asiento_contable")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsientoContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asiento")
    private Long idAsientoContable;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_comprobante", nullable = false)
    private ComprobanteContable comprobante;

    @NotBlank(message = "La cuenta contable no puede estar vacía")
    @Size(max = 50, message = "El código de cuenta no puede exceder 50 caracteres")
    @Column(nullable = false, length = 50)
    private String cuenta;

    @NotNull(message = "El valor del debe no puede ser nulo")
    @DecimalMin(value = "0.0", inclusive = true, message = "Debe ser mayor o igual a 0")
    @Column(precision = 15, scale = 2)
    private BigDecimal debe;

    @NotNull(message = "El valor del haber no puede ser nulo")
    @DecimalMin(value = "0.0", inclusive = true, message = "Haber debe ser mayor o igual a 0")
    @Column(precision = 15, scale = 2)
    private BigDecimal haber;

    @Size(max = 255, message = "La glosa no puede superar los 255 caracteres")
    private String glosa;
}