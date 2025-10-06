package org.example.apprrhh.puesto.application;

import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
import org.example.apprrhh.puesto.application.mapper.PuestoMapper;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.example.apprrhh.puesto.infrastructure.PuestoBusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PuestoServiceTest {
    @Mock
    private PuestoRepository puestoRepository;
    @Mock
    private PuestoMapper puestoMapper;
    @InjectMocks
    private PuestoService puestoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        Puesto puesto = mock(Puesto.class);
        PuestoDTO dto = mock(PuestoDTO.class);
        Page<Puesto> page = new PageImpl<>(Collections.singletonList(puesto));
        when(puestoRepository.findAll(pageable)).thenReturn(page);
        when(puestoMapper.toDto(puesto)).thenReturn(dto);
        Page<PuestoDTO> result = puestoService.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        Long id = 1L;
        Puesto puesto = mock(Puesto.class);
        PuestoDTO dto = mock(PuestoDTO.class);
        when(puestoRepository.findById(id)).thenReturn(Optional.of(puesto));
        when(puestoMapper.toDto(puesto)).thenReturn(dto);
        Optional<PuestoDTO> result = puestoService.findById(id);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testFindById_notFound() {
        when(puestoRepository.findById(anyLong())).thenReturn(Optional.empty());
        Optional<PuestoDTO> result = puestoService.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreate_ok() {
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(2000.0);
        when(request.nivel()).thenReturn("SR");
        when(request.descripcion()).thenReturn("Puesto senior sin palabras prohibidas");
        Puesto entity = mock(Puesto.class);
        Puesto saved = mock(Puesto.class);
        PuestoDTO dto = mock(PuestoDTO.class);
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(puestoMapper.toEntity(any())).thenReturn(entity);
        when(puestoRepository.save(entity)).thenReturn(saved);
        when(puestoMapper.toDto(saved)).thenReturn(dto);
        PuestoDTO result = puestoService.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_salarioBajo() {
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(900.0);
        when(request.nivel()).thenReturn("SR");
        when(request.descripcion()).thenReturn("desc");
        assertThrows(PuestoBusinessException.class, () -> puestoService.create(request));
    }

    @Test
    void testCreate_nivelInvalido() {
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(2000.0);
        when(request.nivel()).thenReturn("TRAINEE");
        when(request.descripcion()).thenReturn("desc");
        assertThrows(PuestoBusinessException.class, () -> puestoService.create(request));
    }

    @Test
    void testCreate_palabraProhibida() {
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(2000.0);
        when(request.nivel()).thenReturn("SR");
        when(request.descripcion()).thenReturn("Este puesto es temporal");
        assertThrows(PuestoBusinessException.class, () -> puestoService.create(request));
    }

    @Test
    void testUpdate_found() {
        Long id = 1L;
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(2000.0);
        when(request.nivel()).thenReturn("SR");
        when(request.descripcion()).thenReturn("desc");
        Puesto puesto = mock(Puesto.class);
        Puesto updated = mock(Puesto.class);
        PuestoDTO dto = mock(PuestoDTO.class);
        when(puestoRepository.findById(id)).thenReturn(Optional.of(puesto));
        doNothing().when(puestoMapper).updateEntityFromRequest(request, puesto);
        when(puestoRepository.save(puesto)).thenReturn(updated);
        when(puestoMapper.toDto(updated)).thenReturn(dto);
        Optional<PuestoDTO> result = puestoService.update(id, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testUpdate_notFound() {
        Long id = 1L;
        PuestoRequest request = mock(PuestoRequest.class);
        when(request.salarioBase()).thenReturn(2000.0);
        when(request.nivel()).thenReturn("SR");
        when(request.descripcion()).thenReturn("desc");
        when(puestoRepository.findById(id)).thenReturn(Optional.empty());
        Optional<PuestoDTO> result = puestoService.update(id, request);
        assertTrue(result.isEmpty());
    }

    @Test
    void testDeleteById() {
        doNothing().when(puestoRepository).deleteById(1L);
        puestoService.deleteById(1L);
        verify(puestoRepository).deleteById(1L);
    }
}
