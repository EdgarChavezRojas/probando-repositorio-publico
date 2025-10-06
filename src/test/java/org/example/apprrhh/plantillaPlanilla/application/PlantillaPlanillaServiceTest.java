package org.example.apprrhh.plantillaPlanilla.application;

import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaDTO;
import org.example.apprrhh.plantillaPlanilla.application.dto.PlantillaPlanillaRequest;
import org.example.apprrhh.plantillaPlanilla.application.mapper.PlantillaPlanillaMapper;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanillaRepository;
import org.example.apprrhh.plantillaPlanilla.infrastructure.PlantillaPlanillaException;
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

class PlantillaPlanillaServiceTest {
    @Mock
    private PlantillaPlanillaRepository repository;
    @Mock
    private PlantillaPlanillaMapper mapper;
    @InjectMocks
    private PlantillaPlanillaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate() {
        PlantillaPlanillaRequest request = mock(PlantillaPlanillaRequest.class);
        when(request.estructuraJson()).thenReturn("{}\n");
        PlantillaPlanilla entity = new PlantillaPlanilla();
        PlantillaPlanilla saved = new PlantillaPlanilla();
        PlantillaPlanillaDTO dto = new PlantillaPlanillaDTO(1L, "nombre", "desc", "{}\n");
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(any())).thenReturn(dto);
        PlantillaPlanillaDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testUpdate() {
        Long id = 1L;
        PlantillaPlanillaRequest request = mock(PlantillaPlanillaRequest.class);
        when(request.nombre()).thenReturn("Nombre");
        when(request.descripcion()).thenReturn("Desc");
        when(request.estructuraJson()).thenReturn("{}\n");
        PlantillaPlanilla entity = new PlantillaPlanilla();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        PlantillaPlanillaDTO dto = new PlantillaPlanillaDTO(id, "Nombre", "Desc", "{}\n");
        when(mapper.toResponse(entity)).thenReturn(dto);
        PlantillaPlanillaDTO result = service.update(id, request);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_found() {
        Long id = 1L;
        PlantillaPlanilla entity = new PlantillaPlanilla();
        PlantillaPlanillaDTO dto = new PlantillaPlanillaDTO(id, "nombre", "desc", "json");
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(dto);
        PlantillaPlanillaDTO result = service.findById(id);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(PlantillaPlanillaException.class, () -> service.findById(1L));
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        PlantillaPlanilla entity = new PlantillaPlanilla();
        PlantillaPlanillaDTO dto = new PlantillaPlanillaDTO(1L, "nombre", "desc", "json");
        Page<PlantillaPlanilla> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<PlantillaPlanillaDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testDelete() {
        Long id = 1L;
        PlantillaPlanilla entity = new PlantillaPlanilla();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        doNothing().when(repository).delete(entity);
        service.delete(id);
        verify(repository).delete(entity);
    }

    @Test
    void testDelete_notFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(PlantillaPlanillaException.class, () -> service.delete(1L));
    }

    @Test
    void testClonar() {
        Long id = 1L;
        PlantillaPlanilla original = new PlantillaPlanilla();
        original.setNombre("Original");
        original.setDescripcion("Desc");
        original.setEstructuraJson("{}\n");
        when(repository.findById(id)).thenReturn(Optional.of(original));
        PlantillaPlanilla saved = new PlantillaPlanilla();
        when(repository.save(any(PlantillaPlanilla.class))).thenReturn(saved);
        PlantillaPlanillaDTO dto = new PlantillaPlanillaDTO(2L, "Original (Clon)", "Desc", "{}\n");
        when(mapper.toResponse(saved)).thenReturn(dto);
        PlantillaPlanillaDTO result = service.clonar(id);
        assertEquals(dto, result);
    }

    @Test
    void testPrevisualizar() {
        Long id = 1L;
        PlantillaPlanilla entity = new PlantillaPlanilla();
        entity.setEstructuraJson("{json}");
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        String result = service.previsualizar(id);
        assertEquals("{json}", result);
    }
}
