package org.example.apprrhh.plantillaBoleta.application;

import org.example.apprrhh.plantillaBoleta.application.dto.EstructuraBoleta;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaDTO;
import org.example.apprrhh.plantillaBoleta.application.dto.PlantillaBoletaRequest;
import org.example.apprrhh.plantillaBoleta.application.mapper.PlantillaBoletaMapper;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoletaRepository;
import org.example.apprrhh.plantillaBoleta.infrastructure.PlantillaBoletaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlantillaBoletaServiceTest {
    @Mock PlantillaBoletaRepository repository;
    @Mock PlantillaBoletaMapper mapper;
    PlantillaBoletaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PlantillaBoletaService(repository, mapper);
    }

    @Test
    void create_deberiaCrearPlantilla() {
        PlantillaBoletaRequest req = mock(PlantillaBoletaRequest.class);
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        PlantillaBoletaDTO dto = mock(PlantillaBoletaDTO.class);
        when(req.estructuraJson()).thenReturn("{\"key\":\"value\"}");
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(mapper.toEntity(any())).thenReturn(entity);
        when(mapper.toResponse(any())).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        PlantillaBoletaDTO result = service.create(req);
        assertEquals(dto, result);
        verify(repository).save(entity);
    }

    @Test
    void create_deberiaLanzarExcepcionSiJsonInvalido() {
        PlantillaBoletaRequest req = mock(PlantillaBoletaRequest.class);
        when(req.estructuraJson()).thenReturn("{invalid json}");
        assertThrows(PlantillaBoletaException.class, () -> service.create(req));
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        PlantillaBoletaDTO dto = mock(PlantillaBoletaDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PlantillaBoleta> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<PlantillaBoletaDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarPlantilla() {
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        PlantillaBoletaDTO dto = mock(PlantillaBoletaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(dto);
        assertEquals(dto, service.findById(1L));
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PlantillaBoletaException.class, () -> service.findById(1L));
    }

    @Test
    void delete_deberiaEliminarPlantilla() {
        doNothing().when(repository).delete(1L);
        service.delete(1L);
        verify(repository).delete(1L);
    }

    @Test
    void update_deberiaActualizarPlantilla() {
        PlantillaBoletaRequest req = mock(PlantillaBoletaRequest.class);
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        PlantillaBoletaDTO dto = mock(PlantillaBoletaDTO.class);
        when(req.estructuraJson()).thenReturn("{\"key\":\"value\"}");
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(req, entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(dto);
        PlantillaBoletaDTO result = service.update(1L, req);
        assertEquals(dto, result);
        verify(mapper).updateEntityFromRequest(any(PlantillaBoletaRequest.class), eq(entity));
        verify(repository).save(entity);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        PlantillaBoletaRequest req = mock(PlantillaBoletaRequest.class);
        when(req.estructuraJson()).thenReturn("{\"key\":\"value\"}");
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PlantillaBoletaException.class, () -> service.update(1L, req));
    }

    @Test
    void previsualizarPlantilla_deberiaRetornarEstructura() {
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getEstructuraJson()).thenReturn("{\"cabecera\":[\"col1\",\"col2\"],\"detalle\":[]}");
        EstructuraBoleta estructura = service.previsualizarPlantilla(1L);
        assertNotNull(estructura);
        assertEquals(List.of("col1", "col2"), estructura.cabecera());
        assertEquals(List.of(), estructura.detalle());
    }

    @Test
    void previsualizarPlantilla_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PlantillaBoletaException.class, () -> service.previsualizarPlantilla(1L));
    }

    @Test
    void previsualizarPlantilla_deberiaLanzarExcepcionSiJsonInvalido() {
        PlantillaBoleta entity = mock(PlantillaBoleta.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getEstructuraJson()).thenReturn("{invalid json}");
        assertThrows(PlantillaBoletaException.class, () -> service.previsualizarPlantilla(1L));
    }
}
