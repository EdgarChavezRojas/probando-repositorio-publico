package org.example.apprrhh.liquidacionAsistenciaDetalle.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistenciaRepository;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleRequest;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.mapper.LiquidacionAsistenciaDetalleMapper;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalleRepository;
import org.example.apprrhh.liquidacionAsistenciaDetalle.infrastructure.LiquidacionAsistenciaDetalleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LiquidacionAsistenciaDetalleServiceTest {
    @Mock
    private LiquidacionAsistenciaDetalleRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private LiquidacionAsistenciaRepository liquidacionRepository;
    @Mock
    private LiquidacionAsistenciaDetalleMapper mapper;
    @InjectMocks
    private LiquidacionAsistenciaDetalleService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearDetalle() {
        LiquidacionAsistenciaDetalleRequest request = mock(LiquidacionAsistenciaDetalleRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idLiquidacionAsistencia()).thenReturn(2L);
        Empleado empleado = mock(Empleado.class);
        LiquidacionAsistencia liquidacion = mock(LiquidacionAsistencia.class);
        LiquidacionAsistenciaDetalle entity = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(liquidacionRepository.findById(2L)).thenReturn(Optional.of(liquidacion));
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        LiquidacionAsistenciaDetalleDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setLiquidacionAsistencia(liquidacion);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        LiquidacionAsistenciaDetalleRequest request = mock(LiquidacionAsistenciaDetalleRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idLiquidacionAsistencia()).thenReturn(2L);
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiLiquidacionNoExiste() {
        LiquidacionAsistenciaDetalleRequest request = mock(LiquidacionAsistenciaDetalleRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idLiquidacionAsistencia()).thenReturn(2L);
        when(liquidacionRepository.existsById(2L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.crear(request));
    }

    @Test
    void actualizar_deberiaActualizarDetalle() {
        LiquidacionAsistenciaDetalleRequest request = mock(LiquidacionAsistenciaDetalleRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idLiquidacionAsistencia()).thenReturn(2L);
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        LiquidacionAsistenciaDetalle existente = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(repository.findById(3L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);

        LiquidacionAsistenciaDetalleDTO result = service.actualizar(3L, request);
        assertEquals(dto, result);
        verify(mapper).updateFromRequest(request, existente);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        LiquidacionAsistenciaDetalleRequest request = mock(LiquidacionAsistenciaDetalleRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idLiquidacionAsistencia()).thenReturn(2L);
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        when(repository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.actualizar(3L, request));
    }

    @Test
    void eliminar_deberiaEliminar() {
        when(repository.existsById(4L)).thenReturn(true);
        service.eliminar(4L);
        verify(repository).deleteById(4L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.existsById(4L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.eliminar(4L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        LiquidacionAsistenciaDetalle entity = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<LiquidacionAsistenciaDetalleDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        when(empleadoRepository.existsById(1L)).thenReturn(true);
        LiquidacionAsistenciaDetalle entity = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(repository.findByEmpleado_IdEmpleado(1L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<LiquidacionAsistenciaDetalleDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        Pageable pageable = mock(Pageable.class);
        when(empleadoRepository.existsById(1L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.listarPorEmpleado(1L, pageable));
    }

    @Test
    void obtenerConsolidadoEmpleado_deberiaRetornarConsolidado() {
        when(empleadoRepository.existsById(1L)).thenReturn(true);
        ConsolidadoEmpleadoDTO consolidado = mock(ConsolidadoEmpleadoDTO.class);
        when(repository.obtenerConsolidadoPorEmpleado(1L)).thenReturn(consolidado);
        ConsolidadoEmpleadoDTO result = service.obtenerConsolidadoEmpleado(1L);
        assertEquals(consolidado, result);
    }

    @Test
    void obtenerConsolidadoEmpleado_deberiaLanzarExcepcionSiNoExiste() {
        when(empleadoRepository.existsById(1L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.obtenerConsolidadoEmpleado(1L));
    }

    @Test
    void obtenerConsolidadoLiquidacion_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        ConsolidadoEmpleadoDTO consolidado = mock(ConsolidadoEmpleadoDTO.class);
        Page<ConsolidadoEmpleadoDTO> page = new PageImpl<>(List.of(consolidado));
        when(repository.obtenerConsolidadoPorLiquidacion(2L, pageable)).thenReturn(page);
        Page<ConsolidadoEmpleadoDTO> result = service.obtenerConsolidadoLiquidacion(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(consolidado, result.getContent().getFirst());
    }

    @Test
    void obtenerConsolidadoLiquidacion_deberiaLanzarExcepcionSiNoExiste() {
        Pageable pageable = mock(Pageable.class);
        when(liquidacionRepository.existsById(2L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.obtenerConsolidadoLiquidacion(2L, pageable));
    }

    @Test
    void listarPorLiquidacion_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        when(liquidacionRepository.existsById(2L)).thenReturn(true);
        LiquidacionAsistenciaDetalle entity = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(repository.findByLiquidacion_IdLiquidacionAsistencia(2L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<LiquidacionAsistenciaDetalleDTO> result = service.listarPorLiquidacion(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorLiquidacion_deberiaLanzarExcepcionSiNoExiste() {
        Pageable pageable = mock(Pageable.class);
        when(liquidacionRepository.existsById(2L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.listarPorLiquidacion(2L, pageable));
    }

    @Test
    void buscarPorLiquidacionYEmpleado_deberiaRetornarDetalle() {
        LiquidacionAsistenciaDetalle entity = mock(LiquidacionAsistenciaDetalle.class);
        LiquidacionAsistenciaDetalleDTO dto = mock(LiquidacionAsistenciaDetalleDTO.class);
        when(repository.findByLiquidacion_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(2L, 1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        LiquidacionAsistenciaDetalleDTO result = service.buscarPorLiquidacionYEmpleado(2L, 1L);
        assertEquals(dto, result);
    }

    @Test
    void buscarPorLiquidacionYEmpleado_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findByLiquidacion_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(2L, 1L)).thenReturn(Optional.empty());
        assertThrows(LiquidacionAsistenciaDetalleException.class, () -> service.buscarPorLiquidacionYEmpleado(2L, 1L));
    }
}

