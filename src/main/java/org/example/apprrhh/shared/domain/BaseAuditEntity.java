package org.example.apprrhh.shared.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Clase base abstracta para entidades de auditoría
 * Proporciona campos estándar de auditoría JPA
 * Usada por todas las entidades de auditoría del sistema
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAuditoria;

    @Column(name = "accion", nullable = false, length = 50)
    private String accion; // CREATE, UPDATE, DELETE

    @Column(name = "campo_modificado", length = 100)
    private String campoModificado;

    @Column(name = "estado_anterior", columnDefinition = "TEXT")
    private String estadoAnterior;

    @Column(name = "estado_actual", columnDefinition = "TEXT")
    private String estadoActual;

    @CreatedDate
    @Column(name = "fecha_auditoria", nullable = false, updatable = false)
    private LocalDateTime fechaAuditoria;

    @CreatedBy
    @Column(name = "usuario_auditoria", nullable = false, updatable = false, length = 100)
    private String usuarioAuditoria;

    @LastModifiedDate
    @JsonIgnore
    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @LastModifiedBy
    @JsonIgnore
    @Column(name = "usuario_modificacion", length = 100)
    private String usuarioModificacion;
}
