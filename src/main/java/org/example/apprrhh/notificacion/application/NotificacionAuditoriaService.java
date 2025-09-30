package org.example.apprrhh.notificacion.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.application.dto.AlertaSeguridad;
import org.example.apprrhh.notificacion.application.dto.AuditoriaStats;
import org.example.apprrhh.notificacion.application.dto.ResumenActividad;
import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.EstadoNotificacion;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacionAuditoriaService {

    private final NotificacionAuditoriaRepository auditoriaRepo;

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoria(Long idNotificacion,
                                  AccionAuditoria accion,
                                  Long usuarioId,
                                  String usuarioEmail,
                                  String ipOrigen,
                                  String userAgent,
                                  String detalles,
                                  EstadoNotificacion estadoAnterior,
                                  EstadoNotificacion estadoNuevo) {
        try {
            var auditoria = NotificacionAuditoria.builder()
                    .idNotificacion(idNotificacion)
                    .accion(accion)
                    .usuarioId(usuarioId)
                    .usuarioEmail(usuarioEmail)
                    .ipOrigen(ipOrigen)
                    .userAgent(userAgent)
                    .detalles(detalles)
                    .estadoAnterior(estadoAnterior)
                    .estadoNuevo(estadoNuevo)
                    .fechaAuditoria(LocalDateTime.now())
                    .build();

            auditoriaRepo.save(auditoria);
            log.info("Auditoría registrada: notificación={}, acción={}, usuario={}",
                    idNotificacion, accion, usuarioId);
        } catch (Exception ex) {
            log.error("Error registrando auditoría: notificación={}, acción={}, error={}",
                    idNotificacion, accion, ex.getMessage(), ex);
        }
    }

    @Async
    @Transactional
    public void registrarCreacion(Long idNotificacion, Long usuarioId, String usuarioEmail,
                                 String ipOrigen, String userAgent) {
        registrarAuditoria(idNotificacion, AccionAuditoria.CREACION,
                          usuarioId, usuarioEmail, ipOrigen, userAgent,
                          "Notificación creada", null, EstadoNotificacion.PENDIENTE);
    }

    @Async
    @Transactional
    public void registrarEnvioExitoso(Long idNotificacion, String detalles) {
        registrarAuditoria(idNotificacion, AccionAuditoria.ENVIO_EXITOSO,
                          null, null, null, null, detalles,
                          EstadoNotificacion.PENDIENTE, EstadoNotificacion.ENVIADO);
    }

    @Async
    @Transactional
    public void registrarEnvioFallido(Long idNotificacion, String error) {
        registrarAuditoria(idNotificacion, AccionAuditoria.ENVIO_FALLIDO,
                          null, null, null, null, "Error: " + error,
                          EstadoNotificacion.PENDIENTE, EstadoNotificacion.FALLIDO);
    }

    @Async
    @Transactional
    public void registrarMarcadoLeido(Long idNotificacion, Long usuarioId, String usuarioEmail,
                                     String ipOrigen, String userAgent) {
        registrarAuditoria(idNotificacion, AccionAuditoria.MARCADO_LEIDO,
                          usuarioId, usuarioEmail, ipOrigen, userAgent,
                          "Notificación marcada como leída", EstadoNotificacion.ENVIADO, EstadoNotificacion.LEIDO);
    }

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoriaToken(Long tokenId,
                                       AccionAuditoria accion,
                                       Long usuarioId,
                                       String usuarioEmail,
                                       String ipOrigen,
                                       String userAgent,
                                       String detalles) {
        try {
            var auditoria = NotificacionAuditoria.builder()
                    .idNotificacion(null) // Los tokens no tienen notificación asociada
                    .accion(accion)
                    .usuarioId(usuarioId)
                    .usuarioEmail(usuarioEmail)
                    .ipOrigen(ipOrigen)
                    .userAgent(userAgent)
                    .detalles("TokenID=" + tokenId + " | " + detalles)
                    .estadoAnterior(null)
                    .estadoNuevo(null)
                    .fechaAuditoria(LocalDateTime.now())
                    .build();

            auditoriaRepo.save(auditoria);
            log.info("Auditoría de token registrada: tokenId={}, acción={}, usuario={}",
                    tokenId, accion, usuarioId);
        } catch (Exception ex) {
            log.error("Error registrando auditoría de token: tokenId={}, acción={}, error={}",
                    tokenId, accion, ex.getMessage(), ex);
        }
    }

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarTokenRegistrado(Long tokenId, Long usuarioId, String usuarioEmail,
                                        String ipOrigen, String userAgent, String plataforma) {
        registrarAuditoriaToken(tokenId, AccionAuditoria.TOKEN_REGISTRADO,
                               usuarioId, usuarioEmail, ipOrigen, userAgent,
                               "Token registrado para plataforma: " + plataforma);
    }

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarTokenDesactivado(Long tokenId, String token) {
        registrarAuditoriaToken(tokenId, AccionAuditoria.TOKEN_DESACTIVADO,
                               null, null, null, null,
                               "Token desactivado: " + token.substring(0, Math.min(10, token.length())) + "...");
    }

    /**
     * Obtiene el historial de auditoría de una notificación específica
     */
    @Transactional(readOnly = true)
    public Page<NotificacionAuditoria> obtenerHistorialNotificacion(Long idNotificacion, Pageable pageable) {
        log.debug("Obteniendo historial de auditoría para notificación: {}", idNotificacion);
        return auditoriaRepo.findByIdNotificacion(idNotificacion, pageable);
    }

    /**
     * Obtiene la auditoría de acciones realizadas por un usuario específico
     */
    @Transactional(readOnly = true)
    public Page<NotificacionAuditoria> obtenerAuditoriaPorUsuario(Long usuarioId, Pageable pageable) {
        log.debug("Obteniendo auditoría para usuario: {}", usuarioId);
        return auditoriaRepo.findByUsuarioId(usuarioId, pageable);
    }

    /**
     * Obtiene auditoría filtrada por tipo de acción
     */
    @Transactional(readOnly = true)
    public Page<NotificacionAuditoria> obtenerAuditoriaPorAccion(AccionAuditoria accion, Pageable pageable) {
        log.debug("Obteniendo auditoría para acción: {}", accion);
        return auditoriaRepo.findByAccion(accion, pageable);
    }

    /**
     * Obtiene auditoría en un rango de fechas específico
     */
    @Transactional(readOnly = true)
    public List<NotificacionAuditoria> obtenerAuditoriaPorRangoFechas(LocalDateTime inicio, LocalDateTime fin) {
        log.debug("Obteniendo auditoría entre {} y {}", inicio, fin);
        return auditoriaRepo.findByFechaAuditoriaBetween(inicio, fin);
    }

    /**
     * Cuenta las ocurrencias de una acción desde una fecha específica
     */
    @Transactional(readOnly = true)
    public long contarAccionesDesdeFecha(AccionAuditoria accion, LocalDateTime fecha) {
        log.debug("Contando acciones {} desde {}", accion, fecha);
        return auditoriaRepo.countByAccionAndFechaAuditoriaAfter(accion, fecha);
    }

    /**
     * Obtiene estadísticas de auditoría para reportes
     */
    @Transactional(readOnly = true)
    public AuditoriaStats obtenerEstadisticasAuditoria(LocalDateTime fechaInicio) {
        log.debug("Generando estadísticas de auditoría desde: {}", fechaInicio);

        long creaciones = contarAccionesDesdeFecha(AccionAuditoria.CREACION, fechaInicio);
        long enviosExitosos = contarAccionesDesdeFecha(AccionAuditoria.ENVIO_EXITOSO, fechaInicio);
        long enviosFallidos = contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, fechaInicio);
        long marcadosLeidos = contarAccionesDesdeFecha(AccionAuditoria.MARCADO_LEIDO, fechaInicio);
        long tokensRegistrados = contarAccionesDesdeFecha(AccionAuditoria.TOKEN_REGISTRADO, fechaInicio);
        long tokensDesactivados = contarAccionesDesdeFecha(AccionAuditoria.TOKEN_DESACTIVADO, fechaInicio);

        return AuditoriaStats.builder()
                .fechaInicio(fechaInicio)
                .fechaConsulta(LocalDateTime.now())
                .totalCreaciones(creaciones)
                .totalEnviosExitosos(enviosExitosos)
                .totalEnviosFallidos(enviosFallidos)
                .totalMarcadosLeidos(marcadosLeidos)
                .totalTokensRegistrados(tokensRegistrados)
                .totalTokensDesactivados(tokensDesactivados)
                .tasaExito(enviosExitosos + enviosFallidos >
                          0 ? (double) enviosExitosos / (enviosExitosos + enviosFallidos) * 100 : 0)
                .build();
    }

    /**
     * Busca actividad sospechosa basada en patrones anómalos
     */
    @Transactional(readOnly = true)
    public List<AlertaSeguridad> detectarActividadSospechosa(LocalDateTime fechaInicio) {
        log.debug("Detectando actividad sospechosa desde: {}", fechaInicio);

        List<AlertaSeguridad> alertas = new java.util.ArrayList<>();

        // Detectar exceso de fallos por usuario
        // Nota: Esto requeriría consultas adicionales en el repository que podrías agregar

        // Por ahora, detectamos patrones básicos
        long fallos = contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, fechaInicio);
        long total = contarAccionesDesdeFecha(AccionAuditoria.CREACION, fechaInicio);

        if (total > 0 && (double) fallos / total > 0.3) { // Más del 30% de fallos
            alertas.add(AlertaSeguridad.builder()
                    .tipo("ALTA_TASA_FALLOS")
                    .descripcion("Alta tasa de fallos en notificaciones: " + fallos + "/" + total)
                    .severidad("MEDIA")
                    .fechaDeteccion(LocalDateTime.now())
                    .build());
        }

        return alertas;
    }

    /**
     * Obtiene un resumen de actividad reciente para el dashboard
     */
    @Transactional(readOnly = true)
    public ResumenActividad obtenerResumenActividad() {
        LocalDateTime hace24Horas = LocalDateTime.now().minusHours(24);
        LocalDateTime hace7Dias = LocalDateTime.now().minusDays(7);

        return ResumenActividad.builder()
                .notificacionesUltimas24h(contarAccionesDesdeFecha(AccionAuditoria.CREACION, hace24Horas))
                .fallosUltimas24h(contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, hace24Horas))
                .exitosUltimas24h(contarAccionesDesdeFecha(AccionAuditoria.ENVIO_EXITOSO, hace24Horas))
                .tokensRegistradosUltimos7Dias(contarAccionesDesdeFecha(AccionAuditoria.TOKEN_REGISTRADO, hace7Dias))
                .build();
    }

    
}
