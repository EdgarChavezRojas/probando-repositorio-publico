package org.example.apprrhh.analisisSentimiento.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDateTime;

@Entity
@Table(name = "analisis_sentimiento",
        indexes = {
                @Index(name = "idx_analisis_sent_id_empleado", columnList = "id_empleado"),
                @Index(name = "idx_analisis_sent_origen", columnList = "origen"),
                @Index(name = "idx_analisis_sent_ts", columnList = "ts")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "empleado")
public class AnalisisSentimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_sent")
    private Long idSent;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private OrigenSentimiento origen;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;

    @NotNull
    @DecimalMin(value = "-1.0") @DecimalMax(value = "1.0")
    @Column(nullable = false)
    private Double score;

    @Column(nullable = false)
    private LocalDateTime ts;

    @Version
    private Long version;

    @PrePersist
    private void prePersist() {
        if (this.ts == null) {
            this.ts = LocalDateTime.now();
        }
    }
}