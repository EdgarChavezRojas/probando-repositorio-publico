package org.example.apprrhh.notificacion.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion_auditoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@EntityListeners(AuditingEntityListener.class)
public class NotificacionAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long idAuditoria;

    @Column(name = "id_notificacion", nullable = false)
    private Long idNotificacion;

    @Column(name = "accion", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private AccionAuditoria accion;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "usuario_email", length = 100)
    private String usuarioEmail;

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "detalles", length = 1000)
    private String detalles;

    @Column(name = "estado_anterior", length = 20)
    @Enumerated(EnumType.STRING)
    private EstadoNotificacion estadoAnterior;

    @Column(name = "estado_nuevo", length = 20)
    @Enumerated(EnumType.STRING)
    private EstadoNotificacion estadoNuevo;

    @CreatedDate
    @Column(name = "fecha_auditoria", nullable = false, updatable = false)
    private LocalDateTime fechaAuditoria;


}
