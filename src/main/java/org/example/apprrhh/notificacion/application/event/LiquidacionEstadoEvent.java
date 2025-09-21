package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;

public record LiquidacionEstadoEvent(Long idEmpleado, Long idLiquidacion, EstadoLiquidacion estado, String periodo) { }

