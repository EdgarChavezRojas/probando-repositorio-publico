package org.example.apprrhh.cvEmbedding.application;

import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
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

class CvEmbeddingServiceTest {
    @Mock
    private CvEmbeddingRepository repository;
    @Mock
    private CvRepository cvRepository;
    @Mock
    private CvEmbeddingGenerator generator;
    @InjectMocks
    private CvEmbeddingService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void regenerarEmbeddings_conModelo_llamaGenerador() {
        when(cvRepository.existsById(1L)).thenReturn(true);
        service.regenerarEmbeddings(1L, "modelo");
        verify(generator).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaVacia_generaNuevo() {
        when(cvRepository.existsById(1L)).thenReturn(true);
        when(repository.findByCvId(1L)).thenReturn(List.of());
        service.regenerarEmbeddings(1L, null);
        verify(generator).generarEmbeddingAsync(1L, null);
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaConEmbeddings_regeneraTodos() {
        when(cvRepository.existsById(1L)).thenReturn(true);
        CvEmbedding emb1 = mock(CvEmbedding.class);
        CvEmbedding emb2 = mock(CvEmbedding.class);
        when(emb1.getModelo()).thenReturn("modelo1");
        when(emb2.getModelo()).thenReturn("modelo2");
        when(repository.findByCvId(1L)).thenReturn(List.of(emb1, emb2));
        service.regenerarEmbeddings(1L, null);
        verify(generator).generarEmbeddingAsync(1L, "modelo1");
        verify(generator).generarEmbeddingAsync(1L, "modelo2");
    }

    @Test
    void regenerarEmbeddings_lanzaExcepcionSiNoExisteCv() {
        when(cvRepository.existsById(1L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.regenerarEmbeddings(1L, "modelo"));
    }

    @Test
    void eliminarEmbeddingsPorCv_deberiaEliminarTodos() {
        doNothing().when(repository).deleteByCvId(1L);
        service.eliminarEmbeddingsPorCv(1L);
        verify(repository).deleteByCvId(1L);
    }
}
