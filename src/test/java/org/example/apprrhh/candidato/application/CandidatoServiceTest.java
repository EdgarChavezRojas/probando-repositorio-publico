package org.example.apprrhh.candidato.application;

import org.example.apprrhh.candidato.application.dto.CandidatoDTO;
import org.example.apprrhh.candidato.application.dto.CandidatoRequest;
import org.example.apprrhh.candidato.application.mapper.CandidatoMapper;
import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.candidato.infrastructure.CandidatoBusinessException;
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

class CandidatoServiceTest {
    @Mock
    private CandidatoRepository candidatoRepository;
    @Mock
    private CandidatoMapper candidatoMapper;
    @InjectMocks
    private CandidatoService candidatoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAllShouldReturnPageOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        Candidato candidato = mock(Candidato.class);
        CandidatoDTO dto = mock(CandidatoDTO.class);
        Page<Candidato> page = new PageImpl<>(List.of(candidato));
        when(candidatoRepository.findAll(pageable)).thenReturn(page);
        when(candidatoMapper.toDto(candidato)).thenReturn(dto);
        Page<CandidatoDTO> result = candidatoService.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByIdShouldReturnDTOIfExists() {
        Candidato candidato = mock(Candidato.class);
        CandidatoDTO dto = mock(CandidatoDTO.class);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.of(candidato));
        when(candidatoMapper.toDto(candidato)).thenReturn(dto);
        Optional<CandidatoDTO> result = candidatoService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void findByIdShouldReturnEmptyIfNotExists() {
        when(candidatoRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<CandidatoDTO> result = candidatoService.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void createShouldSaveAndReturnDTO() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        Candidato candidato = mock(Candidato.class);
        CandidatoDTO dto = mock(CandidatoDTO.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        when(candidatoMapper.toEntity(any(CandidatoRequest.class))).thenReturn(candidato);
        when(candidatoRepository.save(any(Candidato.class))).thenReturn(candidato);
        when(candidatoMapper.toDto(any(Candidato.class))).thenReturn(dto);
        CandidatoDTO result = candidatoService.create(request);
        assertEquals(dto, result);
    }

    @Test
    void createShouldThrowIfEmailExists() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(true);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.create(request));
        assertTrue(ex.getMessage().contains("Ya existe un candidato"));
    }

    @Test
    void createShouldThrowIfFuenteInvalida() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("NOEXISTE");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.create(request));
        assertTrue(ex.getMessage().contains("Fuente no válida"));
    }

    @Test
    void createShouldThrowIfNombreInvalido() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan123");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.create(request));
        assertTrue(ex.getMessage().contains("El nombre solo puede contener letras"));
    }

    @Test
    void createShouldThrowIfApellidoInvalido() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez123");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.create(request));
        assertTrue(ex.getMessage().contains("El apellido solo puede contener letras"));
    }

    @Test
    void updateShouldUpdateAndReturnDTO() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        Candidato candidato = mock(Candidato.class);
        CandidatoDTO dto = mock(CandidatoDTO.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.of(candidato));
        when(candidatoRepository.save(any())).thenReturn(candidato);
        when(candidatoMapper.toDto(any())).thenReturn(dto);
        Optional<CandidatoDTO> result = candidatoService.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
        verify(candidatoMapper).updateEntityFromRequest(any(CandidatoRequest.class), eq(candidato));
    }

    @Test
    void updateShouldReturnEmptyIfNotFound() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<CandidatoDTO> result = candidatoService.update(1L, request);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateShouldThrowIfEmailExists() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(true);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.update(1L, request));
        assertTrue(ex.getMessage().contains("Ya existe un candidato"));
    }

    @Test
    void updateShouldThrowIfFuenteInvalida() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("NOEXISTE");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.update(1L, request));
        assertTrue(ex.getMessage().contains("Fuente no válida"));
    }

    @Test
    void updateShouldThrowIfNombreInvalido() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan123");
        when(request.apellido()).thenReturn("Pérez");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.update(1L, request));
        assertTrue(ex.getMessage().contains("El nombre solo puede contener letras"));
    }

    @Test
    void updateShouldThrowIfApellidoInvalido() {
        CandidatoRequest request = mock(CandidatoRequest.class);
        when(request.email()).thenReturn("test@email.com");
        when(request.fuente()).thenReturn("LINKEDIN");
        when(request.nombre()).thenReturn("Juan");
        when(request.apellido()).thenReturn("Pérez123");
        when(candidatoRepository.existsByEmail(anyString())).thenReturn(false);
        CandidatoBusinessException ex = assertThrows(CandidatoBusinessException.class, () -> candidatoService.update(1L, request));
        assertTrue(ex.getMessage().contains("El apellido solo puede contener letras"));
    }

    @Test
    void deleteByIdShouldCallRepository() {
        candidatoService.deleteById(1L);
        verify(candidatoRepository).deleteById(1L);
    }
}
