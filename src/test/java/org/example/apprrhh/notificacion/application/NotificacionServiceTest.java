package org.example.apprrhh.notificacion.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.application.dto.NotificacionDTO;
import org.example.apprrhh.notificacion.application.dto.RegistrarTokenRequest;
import org.example.apprrhh.notificacion.application.event.NotificacionCreadaEvent;
import org.example.apprrhh.notificacion.application.mapper.NotificacionMapper;
import org.example.apprrhh.notificacion.domain.*;
import org.example.apprrhh.notificacion.infrastructure.NotificacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {
    @Mock NotificacionRepository notiRepo;
    @Mock DeviceTokenRepository tokenRepo;
    @Mock EmpleadoRepository empleadoRepo;
    @Mock NotificacionMapper mapper;
    @Mock NotificacionAuditoriaService auditoriaService;
    @Mock ApplicationEventPublisher eventPublisher;
    NotificacionService service;

    @BeforeEach
    void setUp() {
        service = new NotificacionService(notiRepo, tokenRepo, empleadoRepo, mapper, auditoriaService, eventPublisher);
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
        when(notiRepo.save(any())).thenReturn(n);
        when(mapper.toDTO(n)).thenReturn(dto);
        when(n.getIdNotificacion()).thenReturn(10L);
        doNothing().when(auditoriaService).registrarCreacion(anyLong(), any(), any(), any(), any());
        doNothing().when(eventPublisher).publishEvent(any());
        NotificacionDTO result = service.enviar(req);
        assertEquals(dto, result);
        verify(notiRepo).save(any());
        verify(auditoriaService).registrarCreacion(anyLong(), any(), any(), any(), any());
        verify(eventPublisher).publishEvent(any(NotificacionCreadaEvent.class));
    }

    @Test
    void enviar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        EnviarNotificacionRequest req = mock(EnviarNotificacionRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotificacionException.class, () -> service.enviar(req));
    }


    @Test
    void enviar_deberiaSerializarDataJson() {
        Empleado emp = mock(Empleado.class);
        EnviarNotificacionRequest req = mock(EnviarNotificacionRequest.class);
        Notificacion n = mock(Notificacion.class);
        NotificacionDTO dto = mock(NotificacionDTO.class);
        Map<String, Object> data = Map.of("key", "value");
        when(req.idEmpleado()).thenReturn(1L);
        when(req.mensaje()).thenReturn("Mensaje");
        when(req.canal()).thenReturn(CanalNotificacion.PUSH);
        when(req.dataJson()).thenReturn(data.toString());
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(notiRepo.save(any())).thenReturn(n);
        when(mapper.toDTO(n)).thenReturn(dto);
        when(n.getIdNotificacion()).thenReturn(10L);
        doNothing().when(auditoriaService).registrarCreacion(anyLong(), any(), any(), any(), any());
        doNothing().when(eventPublisher).publishEvent(any());
        NotificacionDTO result = service.enviar(req);
        assertEquals(dto, result);
        verify(notiRepo).save(any());
    }

    @Test
    void marcarLeida_deberiaActualizarEstadoYRegistrarAuditoria() {
        Notificacion n = mock(Notificacion.class);
        when(notiRepo.findById(1L)).thenReturn(Optional.of(n));
        when(notiRepo.save(n)).thenReturn(n);
        doNothing().when(auditoriaService).registrarMarcadoLeido(anyLong(), any(), any(), any(), any());
        service.marcarLeida(1L);
        verify(n).setEstado(EstadoNotificacion.LEIDO);
        verify(notiRepo).save(n);
        verify(auditoriaService).registrarMarcadoLeido(anyLong(), any(), any(), any(), any());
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
        // No dependencias de Spring, solo Mockito
        Map<EstadoNotificacion, Long> result = service.analyticsPorEstado(1L);
        assertEquals(2, result.size());
        assertEquals(5L, result.get(EstadoNotificacion.ENVIADO));
        assertEquals(2L, result.get(EstadoNotificacion.FALLIDO));
    }

    @Test
    void registrarToken_deberiaRegistrarTokenYAuditoria() {
        RegistrarTokenRequest req = mock(RegistrarTokenRequest.class);
        Empleado emp = mock(Empleado.class);
        DeviceToken token = mock(DeviceToken.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.token()).thenReturn("token");
        when(req.plataforma()).thenReturn("android");
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(emp));
        when(tokenRepo.existsByToken("token")).thenReturn(false);
        when(tokenRepo.save(any())).thenReturn(token);
        doNothing().when(auditoriaService).registrarTokenRegistrado(any(), any(), any(), any(), any(), any());
        service.registrarToken(req);
        verify(tokenRepo).save(any());
        verify(auditoriaService).registrarTokenRegistrado(any(), any(), any(), any(), any(), any());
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
        verify(auditoriaService, never()).registrarTokenRegistrado(any(), any(), any(), any(), any(), any());
    }

    @Test
    void registrarToken_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        RegistrarTokenRequest req = mock(RegistrarTokenRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(tokenRepo.existsByToken(any())).thenReturn(false);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotificacionException.class, () -> service.registrarToken(req));
    }

    @Test
    void desactivarToken_deberiaDesactivarTokenYRegistrarAuditoria() {
        DeviceToken token = mock(DeviceToken.class);
        when(tokenRepo.findByToken("token")).thenReturn(Optional.of(token));
        when(tokenRepo.save(token)).thenReturn(token);
        doNothing().when(auditoriaService).registrarTokenDesactivado(any(), any());
        service.desactivarToken("token");
        verify(token).setActivo(false);
        verify(tokenRepo).save(token);
        verify(auditoriaService).registrarTokenDesactivado(any(), any());
    }

    @Test
    void desactivarToken_noHaceNadaSiNoExiste() {
        when(tokenRepo.findByToken("token")).thenReturn(Optional.empty());
        service.desactivarToken("token");
        verify(tokenRepo, never()).save(any());
        verify(auditoriaService, never()).registrarTokenDesactivado(any(), any());
    }
}
