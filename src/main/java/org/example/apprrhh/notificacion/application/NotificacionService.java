package org.example.apprrhh.notificacion.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.channel.EmailNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.InAppNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.NotificacionChannel;
import org.example.apprrhh.notificacion.application.channel.PushNotificationChannel;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.application.dto.NotificacionDTO;
import org.example.apprrhh.notificacion.application.dto.RegistrarTokenRequest;
import org.example.apprrhh.notificacion.application.dto.UserInfo;
import org.example.apprrhh.notificacion.application.mapper.NotificacionMapper;
import org.example.apprrhh.notificacion.domain.*;
import org.example.apprrhh.notificacion.infrastructure.AlertingService;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacionService {

    private final NotificacionRepository notiRepo;
    private final DeviceTokenRepository tokenRepo;
    private final EmpleadoRepository empleadoRepo;
    private final NotificacionMapper mapper;
    private final NotificacionAuditoriaService auditoriaService;
    private final AlertingService alertingService;

    private final PushNotificationChannel pushChannel;
    private final EmailNotificationChannel emailChannel;
    private final InAppNotificationChannel inAppChannel;

    @Transactional
    public NotificacionDTO enviar(@Valid EnviarNotificacionRequest req) {
        return enviar(req, null, null, null);
    }

    @Transactional
    public NotificacionDTO enviar(@Valid EnviarNotificacionRequest req, String ipOrigen, String userAgent, String userEmail) {
        var emp = empleadoRepo.findById(req.idEmpleado())
                .orElseThrow(() -> new NotificacionException("Empleado no existe: " + req.idEmpleado()));

        ValidationUtils.notBlank(req.mensaje(), "El mensaje no puede estar vacío");

        String jsonData = null;
        if (req.dataJson() != null) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                jsonData = mapper.writeValueAsString(req.dataJson());
            } catch (Exception ex) {
                throw new NotificacionException("Error al serializar dataJson: " + ex.getMessage());
            }
        }

        var n = Notificacion.builder()
                .empleado(emp)
                .canal(req.canal())
                .titulo(req.titulo())
                .mensaje(req.mensaje())
                .dataJson(jsonData)
                .fechaEnvio(LocalDateTime.now())
                .estado(EstadoNotificacion.PENDIENTE)
                .build();

        n = notiRepo.save(n);

        // Registrar auditoría de creación con datos del controller
        var userInfo = getCurrentUserInfo();
        if (ipOrigen != null) userInfo.setIpOrigen(ipOrigen);
        if (userAgent != null) userInfo.setUserAgent(userAgent);
        if (userEmail != null) userInfo.setEmail(userEmail);

        auditoriaService.registrarCreacion(n.getIdNotificacion(), userInfo.getUserId(), userInfo.getEmail(),
                                         userInfo.getIpOrigen(), userInfo.getUserAgent());

        // envío asíncrono para no bloquear
        dispatchAsync(n.getIdNotificacion());

        return mapper.toDTO(n);
    }

    @Async
    @Transactional
    public void dispatchAsync(Long idNotificacion) {
        var n = notiRepo.findById(idNotificacion).orElse(null);
        if (n == null) return;

        try {
            var canal = n.getCanal();
            log.info("[Notificacion] Enviando id={} canal={} empleado={}", n.getIdNotificacion(), canal, n.getEmpleado().getIdEmpleado());
            resolveChannel(canal).enviar(n);
            n.setEstado(EstadoNotificacion.ENVIADO);
            notiRepo.save(n);

            // Registrar auditoría de envío exitoso
            auditoriaService.registrarEnvioExitoso(n.getIdNotificacion(),
                    "Enviado exitosamente por canal: " + canal);
        } catch (Exception ex) {
            log.error("[Notificacion] Error enviando id={}: {}", n.getIdNotificacion(), ex.getMessage(), ex);
            n.setEstado(EstadoNotificacion.FALLIDO);
            notiRepo.save(n);

            // Registrar auditoría de envío fallido
            auditoriaService.registrarEnvioFallido(n.getIdNotificacion(), ex.getMessage());

            // Enviar alerta de fallo específica por canal
            alertingService.enviarAlertaFalloNotificacion(
                n.getIdNotificacion(),
                n.getCanal().toString(),
                ex.getMessage(),
                n.getEmpleado().getIdEmpleado()
            );
        }
    }

    @Transactional
    public void marcarLeida(Long idNotificacion) {
        var n = notiRepo.findById(idNotificacion)
                .orElseThrow(() -> new NotificacionException("Notificación no encontrada"));

        n.setEstado(EstadoNotificacion.LEIDO);
        notiRepo.save(n);

        // Registrar auditoría de marcado como leído
        var userInfo = getCurrentUserInfo();
        auditoriaService.registrarMarcadoLeido(idNotificacion, userInfo.getUserId(), userInfo.getEmail(),
                                             userInfo.getIpOrigen(), userInfo.getUserAgent());
    }
    @Transactional(readOnly = true)
    public Page<NotificacionDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return notiRepo.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<NotificacionDTO> listarPorRango(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        ValidationUtils.notNull(desde, "desde requerido");
        ValidationUtils.notNull(hasta, "hasta requerido");
        ValidationUtils.isTrue(!hasta.isBefore(desde), "Rango de fechas inválido");
        return notiRepo.findByRangoFechas(desde, hasta, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Map<EstadoNotificacion, Long> analyticsPorEstado(Long idEmpleado) {
        Map<EstadoNotificacion, Long> res = new EnumMap<>(EstadoNotificacion.class);
        for (var row : notiRepo.conteoPorEstado(idEmpleado)) {
            var estado = (EstadoNotificacion) row[0];
            var count = (Long) row[1];
            res.put(estado, count);
        }
        return res;
    }

    @Transactional
    public void registrarToken(@Valid RegistrarTokenRequest req) {
        var emp = empleadoRepo.findById(req.idEmpleado())
                .orElseThrow(() -> new NotificacionException("Empleado no existe: " + req.idEmpleado()));
        if (tokenRepo.existsByToken(req.token())) return; // idempotente

        var t = DeviceToken.builder()
                .empleado(emp)
                .token(req.token())
                .plataforma(req.plataforma())
                .activo(true)
                .tsRegistro(LocalDateTime.now())
                .build();
        t = tokenRepo.save(t);

        // Registrar auditoría de token registrado
        var userInfo = getCurrentUserInfo();
        auditoriaService.registrarTokenRegistrado(t.getIdDeviceToken(), userInfo.getUserId(), userInfo.getEmail(),
                                                userInfo.getIpOrigen(), userInfo.getUserAgent(), req.plataforma());
    }

    @Transactional
    public void desactivarToken(String token) {
        tokenRepo.findByToken(token).ifPresent(dt -> {
            dt.setActivo(false);
            tokenRepo.save(dt);

            // Registrar auditoría de token desactivado
            auditoriaService.registrarTokenDesactivado(dt.getIdDeviceToken(), token);
        });
    }

    private NotificacionChannel resolveChannel(CanalNotificacion canal) {
        return switch (canal) {
            case PUSH -> pushChannel;
            case EMAIL -> emailChannel;
            case INAPP -> inAppChannel;
        };
    }

    private UserInfo getCurrentUserInfo() {
        UserInfo userInfo = new UserInfo();

        // Obtener información del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            userInfo.setEmail(auth.getName());
            // Asumiendo que tienes un método para obtener el ID del usuario
            // userInfo.setUserId(getUserIdFromAuthentication(auth));
        }

        // Solo obtener datos del contexto web si están disponibles
        // (para casos donde se llame desde eventos/listeners sin contexto HTTP)
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            userInfo.setUserAgent(request.getHeader("User-Agent"));
            // IP se obtendrá desde el controller
        }

        return userInfo;
    }

}
