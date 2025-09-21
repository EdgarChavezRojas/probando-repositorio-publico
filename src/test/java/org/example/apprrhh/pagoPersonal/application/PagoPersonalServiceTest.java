package org.example.apprrhh.pagoPersonal.application;

import org.example.apprrhh.notificacion.application.event.PagoPersonalEstadoEvent;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoDTO;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalRequest;
import org.example.apprrhh.pagoPersonal.application.mapper.PagoPersonalMapper;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonalRepository;
import org.example.apprrhh.pagoPersonal.infrastructure.PagoPersonalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PagoPersonalServiceTest {
    @Mock PagoPersonalRepository repository;
    @Mock PagoPersonalMapper mapper;
    @Mock ApplicationEventPublisher publisher;
    PagoPersonalService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PagoPersonalService(repository, mapper, publisher);
    }

    @Test
    void crear_deberiaCrearPagoPersonal() {
        PagoPersonalRequest req = mock(PagoPersonalRequest.class);
        PagoPersonal entity = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        when(req.monto()).thenReturn(BigDecimal.TEN);
        when(req.fechaPago()).thenReturn(LocalDateTime.now());
        when(mapper.toEntity(req)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(entity.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(entity.getIdPago()).thenReturn(1L);
        when(entity.getEstado()).thenReturn(EstadoPago.PENDIENTE);
        when(entity.getEmpleado().getIdEmpleado()).thenReturn(2L);
        when(repository.save(entity)).thenReturn(entity);
        PagoPersonalDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(repository).save(entity);
        verify(publisher).publishEvent(any(PagoPersonalEstadoEvent.class));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiMontoInvalido() {
        PagoPersonalRequest req = mock(PagoPersonalRequest.class);
        when(req.monto()).thenReturn(BigDecimal.ZERO);
        when(req.fechaPago()).thenReturn(LocalDateTime.now());
        assertThrows(PagoPersonalException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaFutura() {
        PagoPersonalRequest req = mock(PagoPersonalRequest.class);
        when(req.monto()).thenReturn(BigDecimal.TEN);
        when(req.fechaPago()).thenReturn(LocalDateTime.now().plusDays(1));
        assertThrows(PagoPersonalException.class, () -> service.crear(req));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        PagoPersonal entity = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PagoPersonal> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PagoPersonalDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        PagoPersonal entity = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PagoPersonal> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PagoPersonalDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEstado_deberiaRetornarPagina() {
        PagoPersonal entity = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PagoPersonal> page = new PageImpl<>(List.of(entity));
        when(repository.findByEstado(EstadoPago.PENDIENTE, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PagoPersonalDTO> result = service.listarPorEstado("PENDIENTE", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEstado_deberiaLanzarExcepcionSiEstadoInvalido() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(PagoPersonalException.class, () -> service.listarPorEstado("NO_EXISTE", pageable));
    }

    @Test
    void listarPorRangoFecha_deberiaRetornarPagina() {
        PagoPersonal entity = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PagoPersonal> page = new PageImpl<>(List.of(entity));
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        when(repository.findByFechaPagoBetween(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PagoPersonalDTO> result = service.listarPorRangoFecha(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void consolidarPorEmpleado_deberiaRetornarLista() {
        ConsolidadoPagoEmpleadoDTO dto = mock(ConsolidadoPagoEmpleadoDTO.class);
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        when(repository.consolidadoPorEmpleado(desde, hasta)).thenReturn(List.of(dto));
        List<ConsolidadoPagoEmpleadoDTO> result = service.consolidarPorEmpleado(desde, hasta);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void consolidarPorEmpleado_deberiaLanzarExcepcionSiFechasInvalidas() {
        LocalDateTime desde = LocalDateTime.now();
        LocalDateTime hasta = LocalDateTime.now().minusDays(1);
        assertThrows(PagoPersonalException.class, () -> service.consolidarPorEmpleado(desde, hasta));
    }

    @Test
    void consolidarPorNomina_deberiaRetornarLista() {
        ConsolidadoPagoNominaDTO dto = mock(ConsolidadoPagoNominaDTO.class);
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        when(repository.consolidadoPorNomina(desde, hasta)).thenReturn(List.of(dto));
        List<ConsolidadoPagoNominaDTO> result = service.consolidarPorNomina(desde, hasta);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void consolidarPorNomina_deberiaLanzarExcepcionSiFechasInvalidas() {
        LocalDateTime desde = LocalDateTime.now();
        LocalDateTime hasta = LocalDateTime.now().minusDays(1);
        assertThrows(PagoPersonalException.class, () -> service.consolidarPorNomina(desde, hasta));
    }

    @Test
    void actualizar_deberiaActualizarPagoPersonal() {
        PagoPersonalRequest req = mock(PagoPersonalRequest.class);
        PagoPersonal existente = mock(PagoPersonal.class);
        PagoPersonalDTO dto = mock(PagoPersonalDTO.class);
        when(req.monto()).thenReturn(BigDecimal.TEN);
        when(req.fechaPago()).thenReturn(LocalDateTime.now());
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEstado()).thenReturn(EstadoPago.PENDIENTE).thenReturn(EstadoPago.APLICADO);
        when(existente.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(existente.getIdPago()).thenReturn(1L);
        when(existente.getEmpleado().getIdEmpleado()).thenReturn(2L);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        doNothing().when(mapper).updateFromRequest(req, existente);
        PagoPersonalDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
        verify(mapper).updateFromRequest(req, existente);
        verify(repository).save(existente);
        verify(publisher).publishEvent(any(PagoPersonalEstadoEvent.class));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        PagoPersonalRequest req = mock(PagoPersonalRequest.class);
        when(req.monto()).thenReturn(BigDecimal.TEN);
        when(req.fechaPago()).thenReturn(LocalDateTime.now());
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PagoPersonalException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void eliminar_deberiaEliminarPagoPersonal() {
        PagoPersonal existente = mock(PagoPersonal.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PagoPersonalException.class, () -> service.eliminar(1L));
    }
}

