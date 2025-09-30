package org.example.apprrhh.solicitud.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.shared.domain.BaseAuditEntity;


@Entity
@Table(name = "solicitud_auditoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudAuditoria extends BaseAuditEntity {

    @Column(name = "id_solicitud", nullable = false)
    private Long idSolicitud;

    @Column(name = "id_empleado")
    private Long idEmpleado;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "fecha_solicitud")
    private String fechaSolicitud;

    @Column(name = "desde")
    private String desde;

    @Column(name = "hasta")
    private String hasta;

    @Column(name = "estado")
    private String estado;

    @Column(name = "motivo", length = 500)
    private String motivo;
}
