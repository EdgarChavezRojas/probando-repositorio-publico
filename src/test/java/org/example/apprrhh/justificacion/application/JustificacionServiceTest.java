package org.example.apprrhh.justificacion.application;

import org.example.apprrhh.justificacion.application.dto.JustificacionDTO;
import org.example.apprrhh.justificacion.application.dto.JustificacionDecisionRequest;
import org.example.apprrhh.justificacion.application.dto.JustificacionRequest;
import org.example.apprrhh.justificacion.application.mapper.JustificacionMapper;
import org.example.apprrhh.justificacion.domain.EstadoJustificacion;
import org.example.apprrhh.justificacion.domain.Justificacion;
import org.example.apprrhh.justificacion.domain.JustificacionRepository;
import org.example.apprrhh.justificacion.domain.TipoJustificacion;
import org.example.apprrhh.justificacion.infrastructure.JustificacionBusinessException;
import org.example.apprrhh.notificacion.application.event.JustificacionEstadoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JustificacionServiceTest {
    @Mock
    private JustificacionRepository repository;
    @Mock
    private JustificacionMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private JustificacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearJustificacion() {
        JustificacionRequest request = mock(JustificacionRequest.class);
        when(request.motivo()).thenReturn("Motivo válido para test");
        Justificacion justificacion = mock(Justificacion.class);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(mapper.toEntity(request)).thenReturn(justificacion);
        when(repository.save(justificacion)).thenReturn(justificacion);
        when(justificacion.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(justificacion.getEmpleado().getIdEmpleado()).thenReturn(1L);
        when(justificacion.getIdJust()).thenReturn(2L);
        when(justificacion.getEstado()).thenReturn(EstadoJustificacion.PENDIENTE);
        when(mapper.toDTO(justificacion)).thenReturn(dto);

        JustificacionDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(JustificacionEstadoEvent.class));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiMotivoCorto() {
        JustificacionRequest request = mock(JustificacionRequest.class);
        when(request.motivo()).thenReturn("corto");
        assertThrows(JustificacionBusinessException.class, () -> service.crear(request));
    }

    @Test
    void decidir_deberiaActualizarEstado() {
        Long id = 1L;
        JustificacionDecisionRequest req = mock(JustificacionDecisionRequest.class);
        when(req.estado()).thenReturn("APROBADA"); // Corregido para coincidir con el enum
        when(req.aprobadoPor()).thenReturn(1L);
        Justificacion entity = mock(Justificacion.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(entity.getEmpleado().getIdEmpleado()).thenReturn(1L);
        when(entity.getIdJust()).thenReturn(2L);
        when(entity.getEstado()).thenReturn(EstadoJustificacion.APROBADA);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(mapper.toDTO(entity)).thenReturn(dto);

        JustificacionDTO result = service.decidir(id, req);
        assertEquals(dto, result);
        verify(entity).setEstado(EstadoJustificacion.APROBADA);
        verify(entity).setAprobadoPor(1L);
        verify(publisher).publishEvent(any(JustificacionEstadoEvent.class));
    }

    @Test
    void decidir_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        JustificacionDecisionRequest req = mock(JustificacionDecisionRequest.class);
        assertThrows(JustificacionBusinessException.class, () -> service.decidir(1L, req));
    }

    @Test
    void eliminar_deberiaEliminar() {
        Justificacion entity = mock(Justificacion.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(JustificacionBusinessException.class, () -> service.eliminar(1L));
    }

    @Test
    void actualizar_deberiaActualizarJustificacion() {
        Long id = 1L;
        JustificacionRequest req = mock(JustificacionRequest.class);
        when(req.tipo()).thenReturn("AUSENCIA");
        when(req.motivo()).thenReturn("Motivo actualizado para test");
        Justificacion entity = mock(Justificacion.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(entity.getEmpleado().getIdEmpleado()).thenReturn(1L);
        when(entity.getIdJust()).thenReturn(2L);
        when(entity.getEstado()).thenReturn(EstadoJustificacion.PENDIENTE);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(mapper.toDTO(entity)).thenReturn(dto);

        JustificacionDTO result = service.actualizar(id, req);
        assertEquals(dto, result);
        verify(entity).setTipo(TipoJustificacion.AUSENCIA);
        verify(entity).setMotivo("Motivo actualizado para test");
        verify(entity).setEstado(EstadoJustificacion.PENDIENTE);
        verify(publisher).publishEvent(any(JustificacionEstadoEvent.class));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        JustificacionRequest req = mock(JustificacionRequest.class);
        assertThrows(JustificacionBusinessException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Justificacion just = mock(Justificacion.class);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(repository.findByEmpleado(eq(1L), eq(pageable))).thenReturn(new PageImpl<>(List.of(just)));
        when(mapper.toDTO(just)).thenReturn(dto);
        Page<JustificacionDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEstado_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Justificacion just = mock(Justificacion.class);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(repository.findByEstado(eq(EstadoJustificacion.PENDIENTE), eq(pageable))).thenReturn(new PageImpl<>(List.of(just)));
        when(mapper.toDTO(just)).thenReturn(dto);
        Page<JustificacionDTO> result = service.listarPorEstado("PENDIENTE", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorEmpleadoYEstado_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Justificacion just = mock(Justificacion.class);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(repository.findByEmpleadoAndEstado(eq(1L), eq(EstadoJustificacion.PENDIENTE), eq(pageable))).thenReturn(new PageImpl<>(List.of(just)));
        when(mapper.toDTO(just)).thenReturn(dto);
        Page<JustificacionDTO> result = service.obtenerPorEmpleadoYEstado(1L, EstadoJustificacion.PENDIENTE, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorEmpleadoYEstado_deberiaLanzarExcepcionSiParametrosNulos() {
        Pageable pageable = mock(Pageable.class);
        assertThrows(JustificacionBusinessException.class, () -> service.obtenerPorEmpleadoYEstado(null, EstadoJustificacion.PENDIENTE, pageable));
        assertThrows(JustificacionBusinessException.class, () -> service.obtenerPorEmpleadoYEstado(1L, null, pageable));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Justificacion just = mock(Justificacion.class);
        JustificacionDTO dto = mock(JustificacionDTO.class);
        when(repository.findAll(eq(pageable))).thenReturn(new PageImpl<>(List.of(just)));
        when(mapper.toDTO(just)).thenReturn(dto);
        Page<JustificacionDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
