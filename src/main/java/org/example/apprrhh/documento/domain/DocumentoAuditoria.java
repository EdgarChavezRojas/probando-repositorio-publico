package org.example.apprrhh.documento.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.shared.domain.BaseAuditEntity;

/**
 * Entidad de auditoría para Documento
 * Registra todos los cambios realizados en la entidad Documento
 * Hereda campos base de auditoría de BaseAuditEntity
 */
@Entity
@Table(name = "documento_auditoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentoAuditoria extends BaseAuditEntity {

    @Column(name = "id_documento", nullable = false)
    private Long idDocumento;

    @Column(name = "id_empleado")
    private Long idEmpleado;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "ruta")
    private String ruta;

    @Column(name = "fecha_subida")
    private String fechaSubida;
}
