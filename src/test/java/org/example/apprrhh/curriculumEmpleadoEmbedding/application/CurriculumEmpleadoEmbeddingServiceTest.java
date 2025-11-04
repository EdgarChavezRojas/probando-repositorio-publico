package org.example.apprrhh.curriculumEmpleadoEmbedding.application;

import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbedding;
import org.example.apprrhh.curriculumEmpleadoEmbedding.domain.CurriculumEmpleadoEmbeddingRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.infrastructure.CurriculumEmpleadoEmbeddingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CurriculumEmpleadoEmbeddingServiceTest {
    @Mock
    private CurriculumEmpleadoEmbeddingRepository repository;
    @Mock
    private CurriculumEmpleadoRepository cvRepository;
    @InjectMocks
    private CurriculumEmpleadoEmbeddingService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void generarEmbeddingAsync_deberiaCrearNuevoEmbeddingSiNoExiste() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.empty());
        when(repository.save(any())).thenReturn(mock(CurriculumEmpleadoEmbedding.class));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository).save(any(CurriculumEmpleadoEmbedding.class));
    }

    @Test
    void generarEmbeddingAsync_noRegeneraSiHashIgual() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void generarEmbeddingAsync_regeneraSiHashDistinto() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdCurriculumEmpleadoEmbedding()).thenReturn(5L);
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        when(repository.save(any())).thenReturn(mock(CurriculumEmpleadoEmbedding.class));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository).deleteById(5L);
        verify(repository).save(any(CurriculumEmpleadoEmbedding.class));
    }

    @Test
    void generarEmbeddingAsync_lanzaExcepcionSiCvNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoEmbeddingException.class, () -> service.generarEmbeddingAsync(1L, "modelo"));
    }

    @Test
    void regenerarEmbeddings_conModelo_regeneraSiHashDistinto() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdCurriculumEmpleadoEmbedding()).thenReturn(5L);
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        CurriculumEmpleadoEmbeddingService spyService = spy(new CurriculumEmpleadoEmbeddingService(repository, cvRepository));
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        // Simular el proxy de Spring
        try (var mocked = mockStatic(org.springframework.aop.framework.AopContext.class)) {
            mocked.when(org.springframework.aop.framework.AopContext::currentProxy).thenReturn(spyService);
            spyService.regenerarEmbeddings(1L, "modelo");
        }
        verify(repository).deleteById(5L);
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_conModelo_noRegeneraSiHashIgual() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        CurriculumEmpleadoEmbeddingService spyService = spy(new CurriculumEmpleadoEmbeddingService(repository, cvRepository));
        doNothing().when(spyService).generarEmbeddingAsync(anyLong(), anyString());
        try (var mocked = mockStatic(org.springframework.aop.framework.AopContext.class)) {
            mocked.when(org.springframework.aop.framework.AopContext::currentProxy).thenReturn(spyService);
            spyService.regenerarEmbeddings(1L, "modelo");
        }
        verify(repository, never()).deleteById(anyLong());
        verify(spyService, never()).generarEmbeddingAsync(anyLong(), anyString());
    }

    @Test
    void regenerarEmbeddings_conModelo_generaSiNoExiste() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.empty());
        CurriculumEmpleadoEmbeddingService spyService = spy(new CurriculumEmpleadoEmbeddingService(repository, cvRepository));
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        try (var mocked = mockStatic(org.springframework.aop.framework.AopContext.class)) {
            mocked.when(org.springframework.aop.framework.AopContext::currentProxy).thenReturn(spyService);
            spyService.regenerarEmbeddings(1L, "modelo");
        }
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaVacia_generaNuevo() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoId(1L)).thenReturn(List.of());
        CurriculumEmpleadoEmbeddingService spyService = spy(new CurriculumEmpleadoEmbeddingService(repository, cvRepository));
        doNothing().when(spyService).generarEmbeddingAsync(1L, null);
        try (var mocked = mockStatic(org.springframework.aop.framework.AopContext.class)) {
            mocked.when(org.springframework.aop.framework.AopContext::currentProxy).thenReturn(spyService);
            spyService.regenerarEmbeddings(1L, null);
        }
        verify(spyService).generarEmbeddingAsync(1L, null);
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaConEmbeddings_regeneraSiHashDistinto() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdCurriculumEmpleadoEmbedding()).thenReturn(5L);
        when(emb.getModelo()).thenReturn("modelo");
        when(repository.findByCurriculumEmpleadoId(1L)).thenReturn(List.of(emb));
        CurriculumEmpleadoEmbeddingService spyService = spy(new CurriculumEmpleadoEmbeddingService(repository, cvRepository));
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        try (var mocked = mockStatic(org.springframework.aop.framework.AopContext.class)) {
            mocked.when(org.springframework.aop.framework.AopContext::currentProxy).thenReturn(spyService);
            spyService.regenerarEmbeddings(1L, null);
        }
        verify(repository).deleteById(5L);
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void eliminarEmbeddingsPorCv_deberiaEliminarTodos() {
        doNothing().when(repository).deleteByCurriculumEmpleadoId(1L);
        service.eliminarEmbeddingsPorCv(1L);
        verify(repository).deleteByCurriculumEmpleadoId(1L);
    }
}
