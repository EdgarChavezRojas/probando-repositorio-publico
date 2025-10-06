package org.example.apprrhh.feature.application;

import org.example.apprrhh.feature.application.dto.FeatureDTO;
import org.example.apprrhh.feature.application.dto.FeatureRequest;
import org.example.apprrhh.feature.application.mapper.FeatureMapper;
import org.example.apprrhh.feature.domain.Feature;
import org.example.apprrhh.feature.domain.FeatureRepository;
import org.example.apprrhh.feature.infrastructure.FeatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FeatureServiceTest {
    @Mock
    private FeatureRepository repository;
    @Mock
    private FeatureMapper mapper;
    @InjectMocks
    private FeatureService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new FeatureService(repository, mapper);
    }

    @Test
    void create_deberiaCrearFeature() {
        FeatureRequest request = mock(FeatureRequest.class);
        when(request.nombre()).thenReturn("TestFeature");
        when(request.descripcion()).thenReturn("Descripción");
        Feature entity = mock(Feature.class);
        FeatureDTO dto = mock(FeatureDTO.class);
        when(repository.existsByNombre("TestFeature")).thenReturn(false);
        when(mapper.toEntity(any(FeatureRequest.class))).thenReturn(entity);
        when(repository.save(any(Feature.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        FeatureDTO result = service.create(request);
        verify(repository).existsByNombre("TestFeature");
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaLanzarExcepcionSiNombreNoEsUnico() {
        FeatureRequest request = mock(FeatureRequest.class);
        when(request.nombre()).thenReturn("Duplicado");
        when(repository.existsByNombre("Duplicado")).thenReturn(true);
        assertThrows(FeatureException.class, () -> service.create(request));
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Feature entity = mock(Feature.class);
        FeatureDTO dto = mock(FeatureDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        FeatureDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(FeatureException.class, () -> service.findById(1L));
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        Feature entity = mock(Feature.class);
        FeatureDTO dto = mock(FeatureDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<FeatureDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarFeature() {
        FeatureRequest request = mock(FeatureRequest.class);
        when(request.nombre()).thenReturn("NuevoNombre");
        when(request.descripcion()).thenReturn("NuevaDesc");
        Feature entity = mock(Feature.class);
        FeatureDTO dto = mock(FeatureDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getNombre()).thenReturn("ViejoNombre");
        when(repository.existsByNombre("NuevoNombre")).thenReturn(false);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        FeatureDTO result = service.update(1L, request);
        verify(repository).existsByNombre("NuevoNombre");
        verify(entity).setNombre("NuevoNombre");
        verify(entity).setDescripcion("NuevaDesc");
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        FeatureRequest request = mock(FeatureRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(FeatureException.class, () -> service.update(1L, request));
    }

    @Test
    void update_deberiaLanzarExcepcionSiNombreNoEsUnico() {
        FeatureRequest request = mock(FeatureRequest.class);
        when(request.nombre()).thenReturn("Duplicado");
        Feature entity = mock(Feature.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getNombre()).thenReturn("OtroNombre");
        when(repository.existsByNombre("Duplicado")).thenReturn(true);
        assertThrows(FeatureException.class, () -> service.update(1L, request));
    }

    @Test
    void delete_deberiaEliminarFeature() {
        Feature entity = mock(Feature.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(FeatureException.class, () -> service.delete(1L));
    }
}
