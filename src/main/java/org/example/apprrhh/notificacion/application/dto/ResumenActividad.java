package org.example.apprrhh.notificacion.application.dto;

import lombok.*;

@Builder
@Data
public  class ResumenActividad {
    private long notificacionesUltimas24h;
    private long fallosUltimas24h;
    private long exitosUltimas24h;
    private long tokensRegistradosUltimos7Dias;
}