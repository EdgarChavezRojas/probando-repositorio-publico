package org.example.apprrhh.capacitacion.application;

import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.application.dto.ConsolidadoCapacitacionDTO;
import org.example.apprrhh.capacitacion.application.mapper.CapacitacionMapper;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.example.apprrhh.capacitacion.domain.CapacitacionRepository;

import org.example.apprrhh.capacitacion.infrastructure.CapacitacionException;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.notificacion.application.event.CapacitacionEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CapacitacionServiceTest {
    @Mock
    private CapacitacionRepository repository;
    @Mock
    private CapacitacionMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private CapacitacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearShouldSaveAndPublishEvent() {
        CapacitacionRequest request = mock(CapacitacionRequest.class);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        when(request.resultado()).thenReturn("80"); // Valor válido
        when(request.certificado()).thenReturn(true); // Valor válido
        when(repository.existsByEmpleadoAndCurso(1L, 2L)).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(entity.getEmpleado()).thenReturn(empleado);
        when(entity.getIdCapacitacion()).thenReturn(10L);
        when(entity.getCurso()).thenReturn(curso);
        when(curso.getTitulo()).thenReturn("Java Avanzado");
        when(entity.getFecha()).thenReturn(LocalDate.of(2025, 9, 10));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        CapacitacionDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(CapacitacionEvent.class));
    }

    @Test
    void crearShouldThrowIfDuplicado() {
        CapacitacionRequest request = mock(CapacitacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        when(request.resultado()).thenReturn("80"); // Valor válido
        when(request.certificado()).thenReturn(true); // Valor válido
        when(repository.existsByEmpleadoAndCurso(1L, 2L)).thenReturn(true);
        Exception ex = assertThrows(CapacitacionException.class, () -> service.crear(request));
        assertEquals(CapacitacionException.class, ex.getClass(), "Debe lanzar CapacitacionException, pero fue: " + ex.getClass());
    }

    @Test
    void actualizarShouldUpdateAndPublishEvent() {
        CapacitacionRequest request = mock(CapacitacionRequest.class);
        Capacitacion existente = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        when(request.resultado()).thenReturn("80"); // Valor válido
        when(request.certificado()).thenReturn(true); // Valor válido
        when(existente.getFecha()).thenReturn(LocalDate.of(2025, 9, 10));
        when(existente.getEmpleado()).thenReturn(empleado);
        when(existente.getIdCapacitacion()).thenReturn(10L);
        when(existente.getCurso()).thenReturn(curso);
        when(curso.getTitulo()).thenReturn("Java Avanzado");
        when(mapper.toDTO(existente)).thenReturn(dto);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        CapacitacionDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(mapper).updateFromRequest(request, existente);
        verify(publisher).publishEvent(any(CapacitacionEvent.class));
    }


    @Test
    void eliminarShouldDeleteAndPublishEvent() {
        Capacitacion existente = mock(Capacitacion.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(existente.getEmpleado()).thenReturn(empleado);
        when(existente.getIdCapacitacion()).thenReturn(10L);
        when(existente.getCurso()).thenReturn(curso);
        when(curso.getTitulo()).thenReturn("Java Avanzado");
        when(existente.getFecha()).thenReturn(LocalDate.of(2025, 9, 10));
        service.eliminar(1L);
        verify(repository).deleteById(1L);
        verify(publisher).publishEvent(any(CapacitacionEvent.class));
    }

    @Test
    void eliminarShouldThrowIfNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CapacitacionException.class, () -> service.eliminar(1L));
    }

    @Test
    void listarShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Page<Capacitacion> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CapacitacionDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleadoShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Page<Capacitacion> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CapacitacionDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorCursoShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Page<Capacitacion> page = new PageImpl<>(List.of(entity));
        when(repository.findByCurso(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CapacitacionDTO> result = service.listarPorCurso(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorFechaShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Page<Capacitacion> page = new PageImpl<>(List.of(entity));
        LocalDate desde = LocalDate.of(2025, 1, 1);
        LocalDate hasta = LocalDate.of(2025, 12, 31);
        when(repository.findByFechaBetween(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CapacitacionDTO> result = service.listarPorFecha(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerConsolidadoShouldReturnList() {
        ConsolidadoCapacitacionDTO consolidado = mock(ConsolidadoCapacitacionDTO.class);
        when(repository.obtenerConsolidadoPorEmpleado()).thenReturn(List.of(consolidado));
        List<ConsolidadoCapacitacionDTO> result = service.obtenerConsolidado();
        assertEquals(1, result.size());
        assertEquals(consolidado, result.getFirst());
    }

    @Test
    void filtrarShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Capacitacion entity = mock(Capacitacion.class);
        CapacitacionDTO dto = mock(CapacitacionDTO.class);
        Page<Capacitacion> page = new PageImpl<>(List.of(entity));
        LocalDate desde = LocalDate.of(2025, 1, 1);
        LocalDate hasta = LocalDate.of(2025, 12, 31);
        when(repository.findByFiltros(2L, desde, hasta, true, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<CapacitacionDTO> result = service.filtrar(2L, desde, hasta, true, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
