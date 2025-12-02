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
    @Mock
    private CurriculumEmpleadoEmbeddingGenerator generator;
    @InjectMocks
    private CurriculumEmpleadoEmbeddingService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void regenerarEmbeddings_conModelo_regeneraSiHashDistinto() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        service.regenerarEmbeddings(1L, "modelo");
        verify(generator).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_conModelo_noRegeneraSiHashIgual() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        service.regenerarEmbeddings(1L, "modelo");
        verify(generator, never()).generarEmbeddingAsync(anyLong(), anyString());
    }

    @Test
    void regenerarEmbeddings_conModelo_generaSiNoExiste() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoIdAndModelo(1L, "modelo")).thenReturn(Optional.empty());
        service.regenerarEmbeddings(1L, "modelo");
        verify(generator).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaVacia_generaNuevo() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCurriculumEmpleadoId(1L)).thenReturn(List.of());
        service.regenerarEmbeddings(1L, null);
        verify(generator).generarEmbeddingAsync(1L, null);
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaConEmbeddings_regeneraSiHashDistinto() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoEmbedding emb = mock(CurriculumEmpleadoEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getModelo()).thenReturn("modelo");
        when(repository.findByCurriculumEmpleadoId(1L)).thenReturn(List.of(emb));
        service.regenerarEmbeddings(1L, null);
        verify(generator).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_lanzaExcepcionSiCvNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoEmbeddingException.class, () -> service.regenerarEmbeddings(1L, "modelo"));
    }

    @Test
    void eliminarEmbeddingsPorCv_deberiaEliminarTodos() {
        doNothing().when(repository).deleteByCurriculumEmpleadoId(1L);
        service.eliminarEmbeddingsPorCv(1L);
        verify(repository).deleteByCurriculumEmpleadoId(1L);
    }
}
