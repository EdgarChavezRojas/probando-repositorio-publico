package org.example.apprrhh.notificacion.application.event;

import java.time.LocalDate;

public record SalidaEmpleadoAutorizadaEvent(Long idEmpleado, LocalDate fecha) { }

