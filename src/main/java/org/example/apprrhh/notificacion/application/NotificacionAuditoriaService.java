package org.example.apprrhh.notificacion.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.notificacion.application.dto.AlertaSeguridad;
import org.example.apprrhh.notificacion.application.dto.AuditoriaStats;
import org.example.apprrhh.notificacion.application.dto.RegistrarAuditoriaParams;
import org.example.apprrhh.notificacion.application.dto.ResumenActividad;
import org.example.apprrhh.notificacion.domain.AccionAuditoria;
import org.example.apprrhh.notificacion.domain.EstadoNotificacion;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoria;
import org.example.apprrhh.notificacion.domain.NotificacionAuditoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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

    /**
     * Inyección automática del proxy de Spring para este servicio.

     * Spring utiliza proxies para manejar correctamente las anotaciones @Async y @Transactional.
     * Cuando se llama a un método anotado con @Async o @Transactional desde otro método de la misma clase,
     * la llamada directa (this.metodo()) no pasa por el proxy y las anotaciones no surten efecto.
     * Por eso, se inyecta el propio bean proxy de Spring usando @Autowired y @Lazy en un setter.
     * Así, los métodos públicos pueden llamarse entre sí usando 'self.metodo()', asegurando que las anotaciones
     * funcionen correctamente. Este patrón es recomendado por Spring para casos donde se necesita self-injection.
     * @param self el proxy de Spring para NotificacionAuditoriaService
     */
    @Autowired
    public void setSelf(@Lazy NotificacionAuditoriaService self) {
        this.self = self;
    }
    /**
     * Referencia al proxy de Spring para este servicio.
     * Se utiliza para invocar métodos anotados con @Async/@Transactional desde otros métodos públicos,
     * asegurando que el proxy de Spring gestione correctamente las transacciones y la ejecución asíncrona.
     */
    private NotificacionAuditoriaService self;


    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarAuditoria(RegistrarAuditoriaParams params) {
        if (self != null && self != this) {
            self.registrarAuditoria(params);
            return;
        }
        try {
            var auditoria = NotificacionAuditoria.builder()
                    .idNotificacion(params.idNotificacion())
                    .accion(params.accion())
                    .usuarioId(params.usuarioId())
                    .usuarioEmail(params.usuarioEmail())
                    .ipOrigen(params.ipOrigen())
                    .userAgent(params.userAgent())
                    .detalles(params.detalles())
                    .estadoAnterior(params.estadoAnterior())
                    .estadoNuevo(params.estadoNuevo())
                    .fechaAuditoria(LocalDateTime.now())
                    .build();
            auditoriaRepo.save(auditoria);
            log.info("Auditoría registrada: notificación={}, acción={}, usuario={}",
                    auditoria.getIdNotificacion(), auditoria.getAccion(), auditoria.getUsuarioId());
        } catch (Exception ex) {
            log.error("Error registrando auditoría: notificación={}, acción={}, error={}",
                    params.idNotificacion(), params.accion(), ex.getMessage(), ex);
        }
    }

    @Async
    @Transactional
    public void registrarCreacion(Long idNotificacion, Long usuarioId, String usuarioEmail,
                                 String ipOrigen, String userAgent) {
        if (self != null) {
            self.registrarAuditoria(new RegistrarAuditoriaParams(
                idNotificacion, AccionAuditoria.CREACION,
                usuarioId, usuarioEmail, ipOrigen, userAgent,
                "Notificación creada", null, EstadoNotificacion.PENDIENTE));
        }
    }

    @Async
    @Transactional
    public void registrarEnvioExitoso(Long idNotificacion, String detalles) {
        if (self != null) {
            self.registrarAuditoria(new RegistrarAuditoriaParams(
                idNotificacion, AccionAuditoria.ENVIO_EXITOSO,
                null, null, null, null, detalles,
                EstadoNotificacion.PENDIENTE, EstadoNotificacion.ENVIADO));
        }
    }

    @Async
    @Transactional
    public void registrarEnvioFallido(Long idNotificacion, String error) {
        if (self != null) {
            self.registrarAuditoria(new RegistrarAuditoriaParams(
                idNotificacion, AccionAuditoria.ENVIO_FALLIDO,
                null, null, null, null, String.format("Error: %s", error),
                EstadoNotificacion.PENDIENTE, EstadoNotificacion.FALLIDO));
        }
    }

    @Async
    @Transactional
    public void registrarMarcadoLeido(Long idNotificacion, Long usuarioId, String usuarioEmail,
                                     String ipOrigen, String userAgent) {
        if (self != null) {
            self.registrarAuditoria(new RegistrarAuditoriaParams(
                idNotificacion, AccionAuditoria.MARCADO_LEIDO,
                usuarioId, usuarioEmail, ipOrigen, userAgent,
                "Notificación marcada como leída", EstadoNotificacion.ENVIADO, EstadoNotificacion.LEIDO));
        }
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
                    .detalles(String.format("TokenID=%d | %s", tokenId, detalles))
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
        if (self != null) {
            self.registrarAuditoriaToken(tokenId, AccionAuditoria.TOKEN_REGISTRADO,
                usuarioId, usuarioEmail, ipOrigen, userAgent,
                String.format("Token registrado para plataforma: %s", plataforma));
        }
    }

    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarTokenDesactivado(Long tokenId, String token) {
        if (self != null) {
            self.registrarAuditoriaToken(tokenId, AccionAuditoria.TOKEN_DESACTIVADO,
                null, null, null, null,
                String.format("Token desactivado: %s...", token.substring(0, Math.min(10, token.length()))));
        }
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
        long creaciones = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.CREACION, fechaInicio) : 0;
        long enviosExitosos = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.ENVIO_EXITOSO, fechaInicio) : 0;
        long enviosFallidos = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, fechaInicio) : 0;
        long marcadosLeidos = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.MARCADO_LEIDO, fechaInicio) : 0;
        long tokensRegistrados = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.TOKEN_REGISTRADO, fechaInicio) : 0;
        long tokensDesactivados = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.TOKEN_DESACTIVADO, fechaInicio) : 0;
        return AuditoriaStats.builder()
                .fechaInicio(fechaInicio)
                .fechaConsulta(LocalDateTime.now())
                .totalCreaciones(creaciones)
                .totalEnviosExitosos(enviosExitosos)
                .totalEnviosFallidos(enviosFallidos)
                .totalMarcadosLeidos(marcadosLeidos)
                .totalTokensRegistrados(tokensRegistrados)
                .totalTokensDesactivados(tokensDesactivados)
                .tasaExito(enviosExitosos + enviosFallidos > 0 ? (double) enviosExitosos / (enviosExitosos + enviosFallidos) * 100 : 0)
                .build();
    }

    /**
     * Busca actividad sospechosa basada en patrones anómalos
     */
    @Transactional(readOnly = true)
    public List<AlertaSeguridad> detectarActividadSospechosa(LocalDateTime fechaInicio) {
        log.debug("Detectando actividad sospechosa desde: {}", fechaInicio);
        List<AlertaSeguridad> alertas = new java.util.ArrayList<>();
        long fallos = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, fechaInicio) : 0;
        long total = self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.CREACION, fechaInicio) : 0;
        if (total > 0 && (double) fallos / total > 0.3) {
            alertas.add(AlertaSeguridad.builder()
                    .tipo("ALTA_TASA_FALLOS")
                    .descripcion(String.format("Alta tasa de fallos en notificaciones: %d/%d", fallos, total))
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
                .notificacionesUltimas24h(self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.CREACION, hace24Horas) : 0)
                .fallosUltimas24h(self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.ENVIO_FALLIDO, hace24Horas) : 0)
                .exitosUltimas24h(self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.ENVIO_EXITOSO, hace24Horas) : 0)
                .tokensRegistradosUltimos7Dias(self != null ? self.contarAccionesDesdeFecha(AccionAuditoria.TOKEN_REGISTRADO, hace7Dias) : 0)
                .build();
    }

    
}
