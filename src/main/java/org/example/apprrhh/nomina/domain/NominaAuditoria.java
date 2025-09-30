package org.example.apprrhh.nomina.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.shared.domain.BaseAuditEntity;

/**
 * Entidad de auditoría para Nomina
 * Registra todos los cambios realizados en la entidad Nomina
 * Hereda campos base de auditoría de BaseAuditEntity
 */
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "nomina_auditoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NominaAuditoria extends BaseAuditEntity {

    @Column(name = "id_nomina", nullable = false)
    private Long idNomina;

    @Column(name = "periodo")
    private String periodo;

    @Column(name = "fecha_proceso")
    private String fechaProceso;

    @Column(name = "estado")
    private String estado;

    @Column(name = "id_grupo_planilla")
    private Long idGrupoPlanilla;

    @Column(name = "id_tipo_pago")
    private Long idTipoPago;

    @Column(name = "id_plantilla_planilla")
    private Long idPlantillaPlanilla;

    @Column(name = "id_flujo_aprobacion")
    private Long idFlujoAprobacion;
}
