package org.example.apprrhh.politicaVacaciones.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesDTO;
import org.example.apprrhh.politicaVacaciones.application.dto.PoliticaVacacionesRequest;
import org.example.apprrhh.politicaVacaciones.application.mapper.PoliticaVacacionesMapper;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacacionesRepository;
import org.example.apprrhh.politicaVacaciones.infrasctructure.PoliticaVacacionesBusinessException;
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

class PoliticaVacacionesServiceTest {
    @Mock
    private PoliticaVacacionesRepository repository;
    @Mock
    private PoliticaVacacionesMapper mapper;
    @Mock
    private ObjectMapper objectMapper;
    @InjectMocks
    private PoliticaVacacionesService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Configurar el mock de objectMapper para readTree y el JsonNode para validaciones
        try {
            JsonNode jsonNode = mock(JsonNode.class);
            JsonNode carryOverNode = mock(JsonNode.class);
            when(jsonNode.isObject()).thenReturn(true);
            when(jsonNode.has(eq("prorrateo"))).thenReturn(true);
            when(jsonNode.has(eq("carryOver"))).thenReturn(true);
            when(jsonNode.get(eq("carryOver"))).thenReturn(carryOverNode);
            when(carryOverNode.isObject()).thenReturn(true);
            when(objectMapper.readTree(anyString())).thenReturn(jsonNode);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        PoliticaVacaciones entity = mock(PoliticaVacaciones.class);
        PoliticaVacacionesDTO dto = mock(PoliticaVacacionesDTO.class);
        Page<PoliticaVacaciones> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<PoliticaVacacionesDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        Long id = 1L;
        PoliticaVacaciones entity = mock(PoliticaVacaciones.class);
        PoliticaVacacionesDTO dto = mock(PoliticaVacacionesDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        Optional<PoliticaVacacionesDTO> result = service.findById(id);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        Optional<PoliticaVacacionesDTO> result = service.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreate() {
        PoliticaVacacionesRequest request = mock(PoliticaVacacionesRequest.class);
        PoliticaVacaciones entity = mock(PoliticaVacaciones.class);
        PoliticaVacaciones saved = mock(PoliticaVacaciones.class);
        PoliticaVacacionesDTO dto = mock(PoliticaVacacionesDTO.class);
        doNothing().when(repository).deleteById(anyLong());
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(any())).thenReturn(dto);
        when(request.nombre()).thenReturn("Test");
        when(request.reglasJson()).thenReturn("{\"prorrateo\":true,\"carryOver\":{\"maxDias\":5}}");
        when(request.diasAnuales()).thenReturn(10);
        when(repository.existsByNombreIgnoreCase(anyString())).thenReturn(false);
        PoliticaVacacionesDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_nombreNoUnico() {
        PoliticaVacacionesRequest request = mock(PoliticaVacacionesRequest.class);
        when(request.nombre()).thenReturn("Test");
        when(repository.existsByNombreIgnoreCase(anyString())).thenReturn(true);
        when(request.reglasJson()).thenReturn("{\"prorrateo\":true,\"carryOver\":{\"maxDias\":5}}");
        when(request.diasAnuales()).thenReturn(10);
        assertThrows(PoliticaVacacionesBusinessException.class, () -> service.create(request));
    }

    @Test
    void testDeleteById() {
        doNothing().when(repository).deleteById(1L);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testUpdate_found() {
        Long id = 1L;
        PoliticaVacacionesRequest request = mock(PoliticaVacacionesRequest.class);
        PoliticaVacaciones entity = mock(PoliticaVacaciones.class);
        PoliticaVacaciones updated = mock(PoliticaVacaciones.class);
        PoliticaVacacionesDTO dto = mock(PoliticaVacacionesDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dto);
        when(request.nombre()).thenReturn("Test");
        when(request.reglasJson()).thenReturn("{\"prorrateo\":true,\"carryOver\":{\"maxDias\":5}}");
        when(request.diasAnuales()).thenReturn(10);
        when(repository.existsByNombreIgnoreCase(anyString())).thenReturn(false);
        Optional<PoliticaVacacionesDTO> result = service.update(id, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testUpdate_notFound() {
        Long id = 1L;
        PoliticaVacacionesRequest request = mock(PoliticaVacacionesRequest.class);
        when(repository.findById(id)).thenReturn(Optional.empty());
        when(request.nombre()).thenReturn("Test");
        when(request.reglasJson()).thenReturn("{\"prorrateo\":true,\"carryOver\":{\"maxDias\":5}}");
        when(request.diasAnuales()).thenReturn(10);
        when(repository.existsByNombreIgnoreCase(anyString())).thenReturn(false);
        Optional<PoliticaVacacionesDTO> result = service.update(id, request);
        assertTrue(result.isEmpty());
    }
}
