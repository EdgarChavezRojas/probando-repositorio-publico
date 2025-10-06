package org.example.apprrhh.liquidacionAsistencia.application;

import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaDTO;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaRequest;
import org.example.apprrhh.liquidacionAsistencia.application.mapper.LiquidacionAsistenciaMapper;
import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistenciaRepository;
import org.example.apprrhh.liquidacionAsistencia.infrastructure.LiquidacionAsistenciaException;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalleRepository;
import org.example.apprrhh.notificacion.application.event.LiquidacionEstadoEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LiquidacionAsistenciaServiceTest {
    @Mock
    private LiquidacionAsistenciaRepository repository;
    @Mock
    private LiquidacionAsistenciaMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @Mock
    private LiquidacionAsistenciaDetalleRepository detalleRepo;
    @Mock
    private org.example.apprrhh.shared.config.PaginationProperties paginationProperties;
    @InjectMocks
    private LiquidacionAsistenciaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(paginationProperties.getPageSizeEvents()).thenReturn(10);
        service = new LiquidacionAsistenciaService(repository, mapper, publisher, detalleRepo, paginationProperties);
    }

    @Test
    void crear_deberiaCrearLiquidacionYNotificar() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(request.estado()).thenReturn("PENDIENTE");
        when(request.fechaProceso()).thenReturn(LocalDate.now());
        when(request.idNomina()).thenReturn(1L);
        when(request.periodo()).thenReturn("2025-09");
        LiquidacionAsistencia entity = mock(LiquidacionAsistencia.class);
        LiquidacionAsistenciaDTO dto = mock(LiquidacionAsistenciaDTO.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getIdLiquidacionAsistencia()).thenReturn(10L);
        when(entity.getEstado()).thenReturn(EstadoLiquidacion.PENDIENTE);
        when(entity.getPeriodo()).thenReturn("2025-09");
        when(mapper.toDTO(entity)).thenReturn(dto);
        LiquidacionAsistenciaDetalle detalle = mock(LiquidacionAsistenciaDetalle.class);
        when(detalle.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(detalle.getEmpleado().getIdEmpleado()).thenReturn(2L);
        when(detalleRepo.findByLiquidacion_IdLiquidacionAsistencia(eq(10L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(detalle)));
        when(repository.existsByNomina_IdNominaAndPeriodo(anyLong(), anyString())).thenReturn(false);

        LiquidacionAsistenciaDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(LiquidacionEstadoEvent.class));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiEstadoInvalido() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(request.estado()).thenReturn("INVALIDO");
        when(request.fechaProceso()).thenReturn(LocalDate.now());
        when(request.idNomina()).thenReturn(1L);
        when(request.periodo()).thenReturn("2025-09");
        when(repository.existsByNomina_IdNominaAndPeriodo(anyLong(), anyString())).thenReturn(false);
        assertThrows(LiquidacionAsistenciaException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaFutura() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(request.estado()).thenReturn("GENERADA");
        when(request.fechaProceso()).thenReturn(LocalDate.now().plusDays(1));
        when(request.idNomina()).thenReturn(1L);
        when(request.periodo()).thenReturn("2025-09");
        when(repository.existsByNomina_IdNominaAndPeriodo(anyLong(), anyString())).thenReturn(false);
        assertThrows(LiquidacionAsistenciaException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiYaExisteLiquidacion() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(request.estado()).thenReturn("GENERADA");
        when(request.fechaProceso()).thenReturn(LocalDate.now());
        when(request.idNomina()).thenReturn(1L);
        when(request.periodo()).thenReturn("2025-09");
        when(repository.existsByNomina_IdNominaAndPeriodo(anyLong(), anyString())).thenReturn(true);
        assertThrows(LiquidacionAsistenciaException.class, () -> service.crear(request));
    }

    @Test
    void obtenerTodos_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        LiquidacionAsistencia entity = mock(LiquidacionAsistencia.class);
        LiquidacionAsistenciaDTO dto = mock(LiquidacionAsistenciaDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<LiquidacionAsistenciaDTO> result = service.obtenerTodos(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorId_deberiaRetornarDTO() {
        LiquidacionAsistencia entity = mock(LiquidacionAsistencia.class);
        LiquidacionAsistenciaDTO dto = mock(LiquidacionAsistenciaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        LiquidacionAsistenciaDTO result = service.obtenerPorId(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(LiquidacionAsistenciaException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void actualizar_deberiaActualizarYNotificarSiCambiaEstado() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(request.estado()).thenReturn("APLICADO");
        when(request.fechaProceso()).thenReturn(LocalDate.now());
        when(request.idNomina()).thenReturn(1L);
        when(request.periodo()).thenReturn("2025-09");
        LiquidacionAsistencia existente = mock(LiquidacionAsistencia.class);
        when(existente.getEstado()).thenReturn(EstadoLiquidacion.PENDIENTE).thenReturn(EstadoLiquidacion.APLICADO);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        when(existente.getIdLiquidacionAsistencia()).thenReturn(10L);
        when(existente.getPeriodo()).thenReturn("2025-09");
        LiquidacionAsistenciaDTO dto = mock(LiquidacionAsistenciaDTO.class);
        when(mapper.toDTO(existente)).thenReturn(dto);
        LiquidacionAsistenciaDetalle detalle = mock(LiquidacionAsistenciaDetalle.class);
        when(detalle.getEmpleado()).thenReturn(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(detalle.getEmpleado().getIdEmpleado()).thenReturn(2L);
        when(detalleRepo.findByLiquidacion_IdLiquidacionAsistencia(eq(10L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(detalle)));
        when(repository.existsByNomina_IdNominaAndPeriodo(anyLong(), anyString())).thenReturn(false);

        LiquidacionAsistenciaDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(LiquidacionEstadoEvent.class));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        LiquidacionAsistenciaRequest request = mock(LiquidacionAsistenciaRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(LiquidacionAsistenciaException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void eliminar_deberiaEliminar() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(LiquidacionAsistenciaException.class, () -> service.eliminar(1L));
    }

    @Test
    void buscarPorFecha_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        LiquidacionAsistencia entity = mock(LiquidacionAsistencia.class);
        LiquidacionAsistenciaDTO dto = mock(LiquidacionAsistenciaDTO.class);
        when(repository.findByFechaProceso(any(LocalDate.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<LiquidacionAsistenciaDTO> result = service.buscarPorFecha(LocalDate.now(), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
