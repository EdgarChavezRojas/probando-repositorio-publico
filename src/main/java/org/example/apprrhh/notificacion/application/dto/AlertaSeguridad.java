package org.example.apprrhh.notificacion.application.dto;

import lombok.*;

import java.time.LocalDateTime;

@Builder
@Data
public  class AlertaSeguridad {
    private String tipo;
    private String descripcion;
    private String severidad;
    private LocalDateTime fechaDeteccion;
}