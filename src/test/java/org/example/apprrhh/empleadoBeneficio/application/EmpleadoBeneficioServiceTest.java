package org.example.apprrhh.empleadoBeneficio.application;

import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioDTO;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioRequest;
import org.example.apprrhh.empleadoBeneficio.application.mapper.EmpleadoBeneficioMapper;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficio;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioId;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleadoBeneficioServiceTest {
    @Mock
    private EmpleadoBeneficioRepository repository;
    @Mock
    private EmpleadoBeneficioMapper mapper;
    @InjectMocks
    private EmpleadoBeneficioService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearCorrectamente() {
        EmpleadoBeneficioRequest req = mock(EmpleadoBeneficioRequest.class);
        EmpleadoBeneficio entity = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficio saved = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficioDTO dto = mock(EmpleadoBeneficioDTO.class);
        when(req.fechaInicio()).thenReturn(LocalDate.of(2023, 1, 1));
        when(req.fechaFin()).thenReturn(LocalDate.of(2023, 12, 31));
        when(mapper.toEntity(any(EmpleadoBeneficioRequest.class))).thenReturn(entity);
        when(repository.save(any(EmpleadoBeneficio.class))).thenReturn(saved);
        when(mapper.toDTO(any(EmpleadoBeneficio.class))).thenReturn(dto);
        EmpleadoBeneficioDTO result = service.crear(req);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaFinAntesDeInicio() {
        EmpleadoBeneficioRequest req = mock(EmpleadoBeneficioRequest.class);
        when(req.fechaInicio()).thenReturn(LocalDate.of(2023, 5, 1));
        when(req.fechaFin()).thenReturn(LocalDate.of(2023, 4, 30));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("fin no puede ser anterior"));
    }

    @Test
    void obtenerPorId_deberiaRetornarDTO() {
        EmpleadoBeneficio entity = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficioDTO dto = mock(EmpleadoBeneficioDTO.class);
        when(repository.findById(new EmpleadoBeneficioId(1L, 2L))).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Optional<EmpleadoBeneficioDTO> result = service.obtenerPorId(1L, 2L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void obtenerPorId_deberiaRetornarVacioSiNoExiste() {
        when(repository.findById(new EmpleadoBeneficioId(1L, 2L))).thenReturn(Optional.empty());
        Optional<EmpleadoBeneficioDTO> result = service.obtenerPorId(1L, 2L);
        assertTrue(result.isEmpty());
    }

    @Test
    void listarTodos_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoBeneficio entity = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficioDTO dto = mock(EmpleadoBeneficioDTO.class);
        Page<EmpleadoBeneficio> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoBeneficioDTO> result = service.listarTodos(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarCorrectamente() {
        EmpleadoBeneficioRequest req = mock(EmpleadoBeneficioRequest.class);
        EmpleadoBeneficio entity = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficio saved = mock(EmpleadoBeneficio.class);
        EmpleadoBeneficioDTO dto = mock(EmpleadoBeneficioDTO.class);
        when(repository.findById(new EmpleadoBeneficioId(1L, 2L))).thenReturn(Optional.of(entity));
        when(req.fechaInicio()).thenReturn(LocalDate.of(2023, 1, 1));
        when(req.fechaFin()).thenReturn(LocalDate.of(2023, 12, 31));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        EmpleadoBeneficioDTO result = service.update(1L, 2L, req);
        verify(entity).setFechaInicio(LocalDate.of(2023, 1, 1));
        verify(entity).setFechaFin(LocalDate.of(2023, 12, 31));
        assertEquals(dto, result);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        EmpleadoBeneficioRequest req = mock(EmpleadoBeneficioRequest.class);
        when(repository.findById(new EmpleadoBeneficioId(1L, 2L))).thenReturn(Optional.empty());
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> service.update(1L, 2L, req));
        assertTrue(ex.getMessage().contains("No existe el EmpleadoBeneficio"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiFechaFinAntesDeInicio() {
        EmpleadoBeneficioRequest req = mock(EmpleadoBeneficioRequest.class);
        EmpleadoBeneficio entity = mock(EmpleadoBeneficio.class);
        when(repository.findById(new EmpleadoBeneficioId(1L, 2L))).thenReturn(Optional.of(entity));
        when(req.fechaInicio()).thenReturn(LocalDate.of(2023, 5, 1));
        when(req.fechaFin()).thenReturn(LocalDate.of(2023, 4, 30));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(1L, 2L, req));
        assertTrue(ex.getMessage().contains("fin no puede ser anterior"));
    }

    @Test
    void eliminar_deberiaEliminarCorrectamente() {
        doNothing().when(repository).deleteById(new EmpleadoBeneficioId(1L, 2L));
        service.eliminar(1L, 2L);
        verify(repository).deleteById(new EmpleadoBeneficioId(1L, 2L));
    }
}
