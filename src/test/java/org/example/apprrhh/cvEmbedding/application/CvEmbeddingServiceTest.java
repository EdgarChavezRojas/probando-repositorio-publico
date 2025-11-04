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
    @InjectMocks
    private CvEmbeddingService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void generarEmbeddingAsync_deberiaCrearNuevoEmbeddingSiNoExiste() {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.empty());
        when(repository.save(any())).thenReturn(mock(CvEmbedding.class));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository).save(any(CvEmbedding.class));
    }

    @Test
    void generarEmbeddingAsync_noRegeneraSiHashIgual() {
        Cv cv = mock(Cv.class);
        CvEmbedding emb = mock(CvEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void generarEmbeddingAsync_regeneraSiHashDistinto() {
        Cv cv = mock(Cv.class);
        CvEmbedding emb = mock(CvEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdEmbedding()).thenReturn(5L);
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        when(repository.save(any())).thenReturn(mock(CvEmbedding.class));
        service.generarEmbeddingAsync(1L, "modelo");
        verify(repository).deleteById(5L);
        verify(repository).save(any(CvEmbedding.class));
    }

    @Test
    void generarEmbeddingAsync_lanzaExcepcionSiCvNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.generarEmbeddingAsync(1L, "modelo"));
    }

    @Test
    void regenerarEmbeddings_conModelo_regeneraSiHashDistinto() {
        Cv cv = mock(Cv.class);
        CvEmbedding emb = mock(CvEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdEmbedding()).thenReturn(5L);
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        CvEmbeddingService spyService = spy(new CvEmbeddingService(repository, cvRepository));
        spyService.setSelf(spyService);
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        spyService.regenerarEmbeddings(1L, "modelo");
        verify(repository).deleteById(5L);
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_conModelo_noRegeneraSiHashIgual() {
        Cv cv = mock(Cv.class);
        CvEmbedding emb = mock(CvEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.of(emb));
        CvEmbeddingService spyService = spy(service);
        doNothing().when(spyService).generarEmbeddingAsync(anyLong(), anyString());
        spyService.regenerarEmbeddings(1L, "modelo");
        verify(repository, never()).deleteById(anyLong());
        verify(spyService, never()).generarEmbeddingAsync(anyLong(), anyString());
    }

    @Test
    void regenerarEmbeddings_conModelo_generaSiNoExiste() {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCvIdAndModelo(1L, "modelo")).thenReturn(Optional.empty());
        CvEmbeddingService spyService = spy(new CvEmbeddingService(repository, cvRepository));
        spyService.setSelf(spyService);
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        spyService.regenerarEmbeddings(1L, "modelo");
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaVacia_generaNuevo() {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash1");
        when(repository.findByCvId(1L)).thenReturn(List.of());
        CvEmbeddingService spyService = spy(new CvEmbeddingService(repository, cvRepository));
        spyService.setSelf(spyService);
        doNothing().when(spyService).generarEmbeddingAsync(1L, null);
        spyService.regenerarEmbeddings(1L, null);
        verify(spyService).generarEmbeddingAsync(1L, null);
    }

    @Test
    void regenerarEmbeddings_sinModelo_listaConEmbeddings_regeneraSiHashDistinto() {
        Cv cv = mock(Cv.class);
        CvEmbedding emb = mock(CvEmbedding.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getHashSha256()).thenReturn("hash2");
        when(emb.getCvHashSha256()).thenReturn("hash1");
        when(emb.getIdEmbedding()).thenReturn(5L);
        when(emb.getModelo()).thenReturn("modelo");
        when(repository.findByCvId(1L)).thenReturn(List.of(emb));
        CvEmbeddingService spyService = spy(new CvEmbeddingService(repository, cvRepository));
        spyService.setSelf(spyService);
        doNothing().when(spyService).generarEmbeddingAsync(1L, "modelo");
        spyService.regenerarEmbeddings(1L, null);
        verify(repository).deleteById(5L);
        verify(spyService).generarEmbeddingAsync(1L, "modelo");
    }

    @Test
    void eliminarEmbeddingsPorCv_deberiaEliminarTodos() {
        doNothing().when(repository).deleteByCvId(1L);
        service.eliminarEmbeddingsPorCv(1L);
        verify(repository).deleteByCvId(1L);
    }
}
