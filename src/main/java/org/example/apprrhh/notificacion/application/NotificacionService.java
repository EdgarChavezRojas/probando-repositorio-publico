package org.example.apprrhh.notificacion.application;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.example.apprrhh.notificacion.application.mapper.NotificacionMapper;
import org.example.apprrhh.notificacion.domain.*;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final PushNotificationChannel pushChannel;
    private final EmailNotificationChannel emailChannel;
    private final InAppNotificationChannel inAppChannel;



    @Transactional
    public NotificacionDTO enviar(@Valid EnviarNotificacionRequest req) {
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
        } catch (Exception ex) {
            log.error("[Notificacion] Error enviando id={}: {}", n.getIdNotificacion(), ex.getMessage(), ex);
            n.setEstado(EstadoNotificacion.FALLIDO);
        }
        notiRepo.save(n);
    }

    @Transactional
    public void marcarLeida(Long idNotificacion) {
        var n = notiRepo.findById(idNotificacion)
                .orElseThrow(() -> new NotificacionException("Notificación no encontrada"));
        n.setEstado(EstadoNotificacion.LEIDO);
        notiRepo.save(n);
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
        tokenRepo.save(t);
    }

    @Transactional
    public void desactivarToken(String token) {
        tokenRepo.findByToken(token).ifPresent(dt -> {
            dt.setActivo(false);
            tokenRepo.save(dt);
        });
    }

    private NotificacionChannel resolveChannel(CanalNotificacion canal) {
        return switch (canal) {
            case PUSH -> pushChannel;
            case EMAIL -> emailChannel;
            case INAPP -> inAppChannel;
        };
    }
}