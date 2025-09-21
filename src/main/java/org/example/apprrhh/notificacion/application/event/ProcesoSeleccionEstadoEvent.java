package org.example.apprrhh.notificacion.application.event;

import org.example.apprrhh.procesoSeleccion.domain.EstadoProceso;

public record ProcesoSeleccionEstadoEvent(Long idEmpleado, Long idProceso, EstadoProceso estado) { }

