package org.example.apprrhh.documento.domain;
import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.documento.application.DocumentoAuditListener;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDateTime;

@Entity
@Table(name = "documento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(DocumentoAuditListener.class)
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocumento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TipoDocumento tipo;

    @Column(nullable = false, length = 500)
    private String ruta;

    @Column(nullable = false)
    private LocalDateTime fechaSubida;
}