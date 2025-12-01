package org.example.apprrhh.solicitudVacaciones.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.movVacacional.application.MovVacacionalService;
import org.example.apprrhh.movVacacional.application.dto.MovVacacionalRequest;
import org.example.apprrhh.movVacacional.domain.OrigenMovimiento;
import org.example.apprrhh.movVacacional.domain.TipoMovimiento;
import org.example.apprrhh.notificacion.application.event.SolicitudVacacionesEstadoEvent;
import org.example.apprrhh.saldoVacaciones.application.SaldoVacacionesService;
import org.example.apprrhh.solicitudVacaciones.domain.EstadoSolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacaciones;
import org.example.apprrhh.solicitudVacaciones.domain.SolicitudVacacionesRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listener de eventos para procesar cambios de estado en solicitudes de vacaciones.
 * 
 * Este componente escucha los eventos de cambio de estado de solicitudes de vacaciones
 * y automáticamente actualiza los saldos y crea movimientos vacacionales cuando
 * una solicitud es aprobada.
 * 
 * Solo procesa el estado APROBADA. Los demás estados (PENDIENTE, RECHAZADA, CANCELADA)
 * no requieren actualización de saldos.
 * 
 * @author [Tu Nombre]
 * @version 1.0
 * @since 2025-01-XX
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SolicitudVacacionesEventListener {

    private final SaldoVacacionesService saldoVacacionesService;
    private final MovVacacionalService movVacacionalService;
    private final SolicitudVacacionesRepository solicitudVacacionesRepository;

    /**
     * Método de inicialización para verificar que el listener se registre correctamente.
     */
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("✅ [INIT] SolicitudVacacionesEventListener inicializado y registrado correctamente");
    }

    /**
     * Escucha eventos de cambio de estado de solicitudes de vacaciones.
     * 
     * Cuando una solicitud cambia a estado APROBADA:
     * 1. Obtiene o crea el saldo de vacaciones del empleado para el año correspondiente
     * 2. Actualiza el saldo (disminuye días disponibles, aumenta días usados)
     * 3. Crea un movimiento vacacional para registrar el uso
     * 
     * Nota: Solo procesa el estado APROBADA. Los demás estados (PENDIENTE, RECHAZADA, CANCELADA)
     * no requieren actualización de saldos.
     * 
     * @param event Evento que contiene información sobre el cambio de estado
     */
    @EventListener
    public void handleSolicitudVacacionesEstadoChange(SolicitudVacacionesEstadoEvent event) {
        log.info("📋 [EVENTO] SolicitudVacacionesEstadoEvent recibido - Empleado: {}, Solicitud: {}, Estado: {}",
                event.idEmpleado(), event.idSolicitud(), event.estado());

        // Validar que el evento no sea null
        if (event == null) {
            log.error("❌ [EVENTO] El evento recibido es null");
            return;
        }

        // Validar campos del evento
        if (event.idSolicitud() == null || event.idEmpleado() == null || event.estado() == null) {
            log.error("❌ [EVENTO] El evento tiene campos null - ID Solicitud: {}, ID Empleado: {}, Estado: {}", 
                    event.idSolicitud(), event.idEmpleado(), event.estado());
            return;
        }

        try {
            // Solo procesar si el estado es APROBADA
            // Los demás estados (PENDIENTE, RECHAZADA, CANCELADA) no requieren actualización de saldos
            if (event.estado() != EstadoSolicitudVacaciones.APROBADA) {
                log.debug("ℹ️ [EVENTO] Estado {} no requiere procesamiento de saldos. Solo se procesa APROBADA. Solicitud: {}", 
                        event.estado(), event.idSolicitud());
                return;
            }

            log.info("🔄 [EVENTO] Procesando solicitud APROBADA - ID: {}, Empleado: {}", 
                    event.idSolicitud(), event.idEmpleado());

            // Obtener la solicitud completa para acceder a todos sus datos
            SolicitudVacaciones solicitud = solicitudVacacionesRepository.findById(event.idSolicitud())
                    .orElseThrow(() -> {
                        log.error("❌ [EVENTO] No se encontró la solicitud con ID: {}", event.idSolicitud());
                        return new SolicitudVacacionesException(
                                "No se encontró la solicitud con ID: " + event.idSolicitud());
                    });

            // Validar que la solicitud tenga los datos necesarios
            if (solicitud.getEmpleado() == null) {
                log.error("❌ [EVENTO] La solicitud {} no tiene empleado asociado", event.idSolicitud());
                return;
            }

            if (solicitud.getDesde() == null) {
                log.error("❌ [EVENTO] La solicitud {} no tiene fecha de inicio", event.idSolicitud());
                return;
            }

            if (solicitud.getDiasHabiles() == null) {
                log.error("❌ [EVENTO] La solicitud {} no tiene días hábiles calculados", event.idSolicitud());
                return;
            }

            log.info("✅ [EVENTO] Solicitud encontrada - ID: {}, Empleado: {}, Días hábiles: {}, Fechas: {} a {}",
                    solicitud.getIdSolicitud(),
                    solicitud.getEmpleado().getIdEmpleado(),
                    solicitud.getDiasHabiles(),
                    solicitud.getDesde(),
                    solicitud.getHasta());

            // Procesar la solicitud aprobada
            procesarSolicitudAprobada(solicitud);

            log.info("✅ [EVENTO] Procesamiento completado exitosamente para solicitud ID: {}", 
                    event.idSolicitud());

        } catch (SolicitudVacacionesException e) {
            log.error("❌ [EVENTO] Error de negocio procesando evento - Solicitud: {}, Error: {}", 
                    event.idSolicitud(), e.getMessage(), e);
            // No relanzamos la excepción para no interrumpir el flujo principal
            // pero registramos el error para monitoreo
        } catch (Exception e) {
            log.error("❌ [EVENTO] Error inesperado procesando evento - Solicitud: {}, Empleado: {}, Error: {}", 
                    event.idSolicitud(), event.idEmpleado(), e.getMessage(), e);
            log.error("❌ [EVENTO] Stack trace completo:", e);
            // No relanzamos la excepción para no interrumpir el flujo principal
            // pero registramos el error para monitoreo
        }
    }

    /**
     * Procesa una solicitud aprobada:
     * 1. Obtiene o crea el saldo de vacaciones
     * 2. Actualiza el saldo con los días de la solicitud
     * 3. Crea un movimiento vacacional
     * 
     * @param solicitud Solicitud de vacaciones aprobada
     */
    private void procesarSolicitudAprobada(SolicitudVacaciones solicitud) {
        Long idEmpleado = solicitud.getEmpleado().getIdEmpleado();
        Integer anio = solicitud.getDesde().getYear(); // Año de inicio de las vacaciones
        Integer diasHabiles = solicitud.getDiasHabiles();

        log.info("🔄 [PROCESAMIENTO] Iniciando procesamiento de solicitud aprobada - ID: {}, Empleado: {}, Año: {}, Días hábiles: {}",
                solicitud.getIdSolicitud(), idEmpleado, anio, diasHabiles);

        try {
            // Paso 1: Obtener o crear el saldo de vacaciones
            log.info("🔍 [PASO 1/3] Obteniendo o creando saldo para empleado {} en año {}", idEmpleado, anio);
            var saldoDTO = saldoVacacionesService.obtenerOCrearSaldo(idEmpleado, anio);
            log.info("✅ [PASO 1/3] Saldo obtenido/creado - ID: {}, Días asignados: {}, Días tomados: {}, Días disponibles: {}",
                    saldoDTO.idSaldoVacaciones(), saldoDTO.diasAsignados(), saldoDTO.diasTomados(), saldoDTO.diasSaldo());

            // Paso 2: Actualizar el saldo con los días de la solicitud
            log.info("📝 [PASO 2/3] Actualizando saldo - Empleado: {}, Año: {}, Días a agregar: {}",
                    idEmpleado, anio, diasHabiles);
            var saldoActualizado = saldoVacacionesService.actualizarSaldoPorSolicitud(idEmpleado, anio, diasHabiles);
            log.info("✅ [PASO 2/3] Saldo actualizado - ID: {}, Días asignados: {}, Días tomados: {}, Días disponibles: {}",
                    saldoActualizado.idSaldoVacaciones(), saldoActualizado.diasAsignados(), 
                    saldoActualizado.diasTomados(), saldoActualizado.diasSaldo());

            // Paso 3: Crear movimiento vacacional
            log.info("📋 [PASO 3/3] Creando movimiento vacacional para solicitud {}", solicitud.getIdSolicitud());
            crearMovimientoVacacional(solicitud);

            log.info("✅ [PROCESAMIENTO] Solicitud aprobada procesada exitosamente - ID: {}, Empleado: {}, Año: {}, Días procesados: {}",
                    solicitud.getIdSolicitud(), idEmpleado, anio, diasHabiles);

        } catch (Exception e) {
            log.error("❌ [PROCESAMIENTO] Error procesando solicitud aprobada - ID: {}, Empleado: {}, Año: {}, Error: {}", 
                    solicitud.getIdSolicitud(), idEmpleado, anio, e.getMessage(), e);
            if (e.getCause() != null) {
                log.error("❌ [PROCESAMIENTO] Causa del error: {}", e.getCause().getMessage(), e.getCause());
            }
            // Incluir el mensaje de la excepción original en el mensaje
            String mensajeError = "Error al procesar solicitud aprobada: " + e.getMessage();
            if (e.getCause() != null) {
                mensajeError += " - Causa: " + e.getCause().getMessage();
            }
            throw new SolicitudVacacionesException(mensajeError);
        }
    }

    /**
     * Crea un movimiento vacacional asociado a una solicitud aprobada.
     * 
     * El movimiento registra:
     * - Tipo: DEBITO (descuenta días del saldo)
     * - Origen: SOLICITUD (indica que proviene de una solicitud)
     * - Días: días hábiles de la solicitud
     * - Fecha: fecha de inicio de las vacaciones
     * 
     * @param solicitud Solicitud de vacaciones aprobada
     */
    private void crearMovimientoVacacional(SolicitudVacaciones solicitud) {
        try {
            // Obtener la política de vacaciones del empleado (si existe)
            // Por ahora usamos null, el servicio puede manejarlo
            Long idPolitica = null; // Se puede obtener de la política del empleado si es necesario

            log.info("📋 [MOVIMIENTO] Creando movimiento vacacional - Solicitud: {}, Empleado: {}, Días: {}, Fecha: {}",
                    solicitud.getIdSolicitud(), solicitud.getEmpleado().getIdEmpleado(), 
                    solicitud.getDiasHabiles(), solicitud.getDesde());

            MovVacacionalRequest movimientoRequest = new MovVacacionalRequest(
                    solicitud.getEmpleado().getIdEmpleado(),
                    idPolitica,
                    TipoMovimiento.DEBITO.name(), // Tipo de movimiento: DEBITO (descuenta días)
                    solicitud.getDiasHabiles(), // Días hábiles de la solicitud
                    solicitud.getDesde(), // Fecha de inicio de las vacaciones
                    OrigenMovimiento.SOLICITUD.name(), // Origen: proviene de una solicitud
                    solicitud.getIdSolicitud() // ID de la solicitud que originó el movimiento
            );

            var movimientoCreado = movVacacionalService.crear(movimientoRequest);
            log.info("✅ [MOVIMIENTO] Movimiento vacacional creado exitosamente - ID: {}, Solicitud: {}, Empleado: {}, Días: {}, Tipo: {}, Origen: {}", 
                    movimientoCreado.idMov(), solicitud.getIdSolicitud(), 
                    solicitud.getEmpleado().getIdEmpleado(), solicitud.getDiasHabiles(),
                    TipoMovimiento.DEBITO.name(), OrigenMovimiento.SOLICITUD.name());

        } catch (Exception e) {
            log.error("❌ [MOVIMIENTO] Error creando movimiento vacacional - Solicitud: {}, Empleado: {}, Error: {}", 
                    solicitud.getIdSolicitud(), solicitud.getEmpleado().getIdEmpleado(), 
                    e.getMessage(), e);
            if (e.getCause() != null) {
                log.error("❌ [MOVIMIENTO] Causa del error: {}", e.getCause().getMessage(), e.getCause());
            }
            // No relanzamos la excepción para no interrumpir el proceso de aprobación
            // pero registramos el error para que se pueda investigar
            log.warn("⚠️ [MOVIMIENTO] El movimiento no se creó, pero la aprobación de la solicitud fue exitosa. " +
                    "El saldo ya fue actualizado. Se recomienda revisar este error.");
        }
    }
}

