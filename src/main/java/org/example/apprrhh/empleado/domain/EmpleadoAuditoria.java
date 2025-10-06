package org.example.apprrhh.empleado.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.shared.domain.BaseAuditEntity;

/**
 * Entidad de auditoría para Empleado
 * Registra todos los cambios realizados en la entidad Empleado
 * Hereda campos base de auditoría de BaseAuditEntity
 */
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "empleado_auditoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpleadoAuditoria extends BaseAuditEntity {

    @Column(name = "id_empleado", nullable = false)
    private Long idEmpleado;

    @Column(name = "nro_doc")
    private String nroDoc;

    @Column(name = "tipo_doc")
    private String tipoDoc;

    @Column(name = "estado")
    private String estado;

    @Column(name = "id_departamento")
    private Long idDepartamento;

    @Column(name = "id_puesto")
    private Long idPuesto;

    @Column(name = "id_sucursal")
    private Long idSucursal;

    @Column(name = "fecha_ingreso")
    private String fechaIngreso;

    @Column(name = "genero")
    private String genero;

    @Column(name = "numeroTelefono")
    private String numeroTelefono;
}
