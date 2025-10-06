package org.example.apprrhh.curso.application;

import org.example.apprrhh.curso.application.dto.CursoDTO;
import org.example.apprrhh.curso.application.dto.CursoRequest;
import org.example.apprrhh.curso.application.mapper.CursoMapper;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.example.apprrhh.curso.infrastructure.CursoBusinessException;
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

class CursoServiceTest {
    @Mock
    private CursoRepository cursoRepository;
    @Mock
    private CursoMapper cursoMapper;
    @InjectMocks
    private CursoService cursoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAll_deberiaRetornarPageDeDTOs() {
        Pageable pageable = mock(Pageable.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        Page<Curso> page = new PageImpl<>(List.of(curso));
        when(cursoRepository.findAll(pageable)).thenReturn(page);
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Page<CursoDTO> result = cursoService.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Optional<CursoDTO> result = cursoService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void findById_deberiaRetornarVacioSiNoExiste() {
        when(cursoRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<CursoDTO> result = cursoService.findById(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void create_deberiaCrearCurso() {
        CursoRequest request = mock(CursoRequest.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("TECNOLOGIA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(false);
        when(cursoMapper.toEntity(any(CursoRequest.class))).thenReturn(curso);
        when(cursoRepository.save(any(Curso.class))).thenReturn(curso);
        when(cursoMapper.toDto(any(Curso.class))).thenReturn(dto);
        CursoDTO result = cursoService.create(request);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaLanzarExcepcionSiTituloDuplicado() {
        CursoRequest request = mock(CursoRequest.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("TECNOLOGIA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(true);
        CursoBusinessException ex = assertThrows(CursoBusinessException.class, () -> cursoService.create(request));
        assertTrue(ex.getMessage().contains("Ya existe un curso"));
    }

    @Test
    void create_deberiaLanzarExcepcionSiCategoriaNoValida() {
        CursoRequest request = mock(CursoRequest.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("OTRA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(false);
        CursoBusinessException ex = assertThrows(CursoBusinessException.class, () -> cursoService.create(request));
        assertTrue(ex.getMessage().contains("Categoría no válida"));
    }

    @Test
    void update_deberiaActualizarCurso() {
        CursoRequest request = mock(CursoRequest.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("TECNOLOGIA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(false);
        when(cursoRepository.findById(1L)).thenReturn(Optional.of(curso));
        doNothing().when(cursoMapper).updateEntityFromRequest(request, curso);
        when(cursoRepository.save(curso)).thenReturn(curso);
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Optional<CursoDTO> result = cursoService.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void update_deberiaRetornarVacioSiNoExiste() {
        CursoRequest request = mock(CursoRequest.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("TECNOLOGIA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(false);
        when(cursoRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<CursoDTO> result = cursoService.update(1L, request);
        assertTrue(result.isEmpty());
    }

    @Test
    void update_deberiaLanzarExcepcionSiTituloDuplicado() {
        CursoRequest request = mock(CursoRequest.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("TECNOLOGIA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(true);
        CursoBusinessException ex = assertThrows(CursoBusinessException.class, () -> cursoService.update(1L, request));
        assertTrue(ex.getMessage().contains("Ya existe un curso"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiCategoriaNoValida() {
        CursoRequest request = mock(CursoRequest.class);
        when(request.titulo()).thenReturn("Java");
        when(request.proveedor()).thenReturn("Udemy");
        when(request.categoria()).thenReturn("OTRA");
        when(cursoRepository.existsByTituloAndProveedor("Java", "Udemy")).thenReturn(false);
        CursoBusinessException ex = assertThrows(CursoBusinessException.class, () -> cursoService.update(1L, request));
        assertTrue(ex.getMessage().contains("Categoría no válida"));
    }

    @Test
    void deleteById_deberiaEliminarCurso() {
        doNothing().when(cursoRepository).deleteById(1L);
        cursoService.deleteById(1L);
        verify(cursoRepository).deleteById(1L);
    }

    @Test
    void findByCategoria_deberiaRetornarPageDeDTOs() {
        Pageable pageable = mock(Pageable.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        Page<Curso> page = new PageImpl<>(List.of(curso));
        when(cursoRepository.findByCategoriaIgnoreCase("TECNOLOGIA", pageable)).thenReturn(page);
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Page<CursoDTO> result = cursoService.findByCategoria("TECNOLOGIA", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByProveedor_deberiaRetornarPageDeDTOs() {
        Pageable pageable = mock(Pageable.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        Page<Curso> page = new PageImpl<>(List.of(curso));
        when(cursoRepository.findByProveedorIgnoreCase("Udemy", pageable)).thenReturn(page);
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Page<CursoDTO> result = cursoService.findByProveedor("Udemy", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByDuracionBetween_deberiaRetornarPageDeDTOs() {
        Pageable pageable = mock(Pageable.class);
        Curso curso = mock(Curso.class);
        CursoDTO dto = mock(CursoDTO.class);
        Page<Curso> page = new PageImpl<>(List.of(curso));
        when(cursoRepository.findByDuracionHorasBetween(10, 20, pageable)).thenReturn(page);
        when(cursoMapper.toDto(curso)).thenReturn(dto);
        Page<CursoDTO> result = cursoService.findByDuracionBetween(10, 20, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
