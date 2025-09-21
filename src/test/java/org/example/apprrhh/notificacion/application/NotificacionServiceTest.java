package org.example.apprrhh.notificacion.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.channel.EmailNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.InAppNotificationChannel;
import org.example.apprrhh.notificacion.application.channel.PushNotificationChannel;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.application.dto.NotificacionDTO;
import org.example.apprrhh.notificacion.application.dto.RegistrarTokenRequest;
import org.example.apprrhh.notificacion.application.mapper.NotificacionMapper;
import org.example.apprrhh.notificacion.domain.*;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificacionServiceTest {
    @Mock NotificacionRepository notiRepo;
    @Mock DeviceTokenRepository tokenRepo;
    @Mock EmpleadoRepository empleadoRepo;
    @Mock NotificacionMapper mapper;
    @Mock PushNotificationChannel pushChannel;
    @Mock EmailNotificationChannel emailChannel;
    @Mock InAppNotificationChannel inAppChannel;
    NotificacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new NotificacionService(notiRepo, tokenRepo, empleadoRepo, mapper, pushChannel, emailChannel, inAppChannel);
    }

    @Test
    void enviar_deberiaCrearYDespacharNotificacion() {
        Empleado emp = mock(Empleado.class);
        EnviarNotificacionRequest req = mock(EnviarNotificacionRequest.class);
        Notificacion n = mock(Notificacion.class);
        NotificacionDTO dto = mock(NotificacionDTO.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.mensaje()).thenReturn("Mensaje");
        when(req.canal()).thenReturn(CanalNotificacion.PUSH);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(mapper.toDTO(any())).thenReturn(dto);
        when(notiRepo.save(any())).thenReturn(n);
        when(n.getIdNotificacion()).thenReturn(10L);
        doNothing().when(pushChannel).enviar(any());
        NotificacionDTO result = service.enviar(req);
        assertEquals(dto, result);
        verify(notiRepo).save(any());
    }

    @Test
    void enviar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        EnviarNotificacionRequest req = mock(EnviarNotificacionRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotificacionException.class, () -> service.enviar(req));
    }

    @Test
    void dispatchAsync_deberiaEnviarYActualizarEstado() {
        Notificacion n = mock(Notificacion.class);
        when(notiRepo.findById(1L)).thenReturn(Optional.of(n));
        when(n.getCanal()).thenReturn(CanalNotificacion.PUSH);
        doNothing().when(pushChannel).enviar(n);
        when(notiRepo.save(n)).thenReturn(n);
        service.dispatchAsync(1L);
        verify(n).setEstado(EstadoNotificacion.ENVIADO);
        verify(notiRepo).save(n);
    }

    @Test
    void dispatchAsync_deberiaMarcarFallidoSiExcepcion() {
        Notificacion n = mock(Notificacion.class);
        when(notiRepo.findById(1L)).thenReturn(Optional.of(n));
        when(n.getCanal()).thenReturn(CanalNotificacion.PUSH);
        doThrow(new RuntimeException()).when(pushChannel).enviar(n);
        when(notiRepo.save(n)).thenReturn(n);
        service.dispatchAsync(1L);
        verify(n).setEstado(EstadoNotificacion.FALLIDO);
        verify(notiRepo).save(n);
    }

    @Test
    void marcarLeida_deberiaActualizarEstado() {
        Notificacion n = mock(Notificacion.class);
        when(notiRepo.findById(1L)).thenReturn(Optional.of(n));
        when(notiRepo.save(n)).thenReturn(n);
        service.marcarLeida(1L);
        verify(n).setEstado(EstadoNotificacion.LEIDO);
        verify(notiRepo).save(n);
    }

    @Test
    void marcarLeida_deberiaLanzarExcepcionSiNoExiste() {
        when(notiRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotificacionException.class, () -> service.marcarLeida(1L));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Notificacion n = mock(Notificacion.class);
        NotificacionDTO dto = mock(NotificacionDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Notificacion> page = new PageImpl<>(List.of(n));
        when(notiRepo.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(n)).thenReturn(dto);
        Page<NotificacionDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorRango_deberiaRetornarPagina() {
        Notificacion n = mock(Notificacion.class);
        NotificacionDTO dto = mock(NotificacionDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        Page<Notificacion> page = new PageImpl<>(List.of(n));
        when(notiRepo.findByRangoFechas(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(n)).thenReturn(dto);
        Page<NotificacionDTO> result = service.listarPorRango(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void analyticsPorEstado_deberiaRetornarMapa() {
        Object[] row1 = new Object[]{EstadoNotificacion.ENVIADO, 5L};
        Object[] row2 = new Object[]{EstadoNotificacion.FALLIDO, 2L};
        when(notiRepo.conteoPorEstado(1L)).thenReturn(List.of(row1, row2));
        Map<EstadoNotificacion, Long> result = service.analyticsPorEstado(1L);
        assertEquals(2, result.size());
        assertEquals(5L, result.get(EstadoNotificacion.ENVIADO));
        assertEquals(2L, result.get(EstadoNotificacion.FALLIDO));
    }

    @Test
    void registrarToken_deberiaRegistrarToken() {
        RegistrarTokenRequest req = mock(RegistrarTokenRequest.class);
        Empleado emp = mock(Empleado.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.token()).thenReturn("token");
        when(req.plataforma()).thenReturn("android");
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(tokenRepo.existsByToken("token")).thenReturn(false);
        service.registrarToken(req);
        verify(tokenRepo).save(any());
    }

    @Test
    void registrarToken_deberiaSerIdempotenteSiExiste() {
        RegistrarTokenRequest req = mock(RegistrarTokenRequest.class);
        Empleado emp = mock(Empleado.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.token()).thenReturn("token");
        when(req.plataforma()).thenReturn("android");
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(tokenRepo.existsByToken("token")).thenReturn(true);
        service.registrarToken(req);
        verify(tokenRepo, never()).save(any());
    }

    @Test
    void registrarToken_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        RegistrarTokenRequest req = mock(RegistrarTokenRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotificacionException.class, () -> service.registrarToken(req));
    }

    @Test
    void desactivarToken_deberiaDesactivarToken() {
        DeviceToken token = mock(DeviceToken.class);
        when(tokenRepo.findByToken("token")).thenReturn(Optional.of(token));
        when(tokenRepo.save(token)).thenReturn(token);
        service.desactivarToken("token");
        verify(token).setActivo(false);
        verify(tokenRepo).save(token);
    }

    @Test
    void desactivarToken_noHaceNadaSiNoExiste() {
        when(tokenRepo.findByToken("token")).thenReturn(Optional.empty());
        service.desactivarToken("token");
        verify(tokenRepo, never()).save(any());
    }
}

