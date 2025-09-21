package org.example.apprrhh.boletaDeduccion.application;

import org.example.apprrhh.Deduccion.domain.Deduccion;
import org.example.apprrhh.Deduccion.domain.DeduccionRepository;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionDTO;
import org.example.apprrhh.boletaDeduccion.application.dto.BoletaDeduccionRequest;
import org.example.apprrhh.boletaDeduccion.application.mapper.BoletaDeduccionMapper;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccion;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionId;
import org.example.apprrhh.boletaDeduccion.domain.BoletaDeduccionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaDeduccionServiceTest {
    @Mock
    private BoletaDeduccionRepository repository;
    @Mock
    private BoletaDeduccionMapper mapper;
    @Mock
    private DeduccionRepository deduccionRepository;
    @InjectMocks
    private BoletaDeduccionService service;

    @Test
    void crearThrowsExceptionForNegativeMonto() {
        BoletaDeduccionRequest request = new BoletaDeduccionRequest(1L, 2L, -100.0);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> service.crear(request));
        assertEquals("El monto de la deducción no puede ser negativo.", exception.getMessage());
    }

    @Test
    void crearSavesAndReturnsBoletaDeduccion() {
        BoletaDeduccionRequest request = new BoletaDeduccionRequest(1L, 2L, 100.0);
        BoletaDeduccion entity = new BoletaDeduccion();
        BoletaDeduccionDTO dto = new BoletaDeduccionDTO(1L, 2L, 100.0);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        BoletaDeduccionDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void obtenerPorIdReturnsBoletaDeduccionWhenExists() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        BoletaDeduccion entity = new BoletaDeduccion();
        BoletaDeduccionDTO dto = new BoletaDeduccionDTO(1L, 2L, 100.0);
        when(repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Optional<BoletaDeduccionDTO> result = service.obtenerPorId(idBoleta, idDeduccion);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void obtenerPorIdReturnsEmptyWhenNotExists() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        when(repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))).thenReturn(Optional.empty());
        Optional<BoletaDeduccionDTO> result = service.obtenerPorId(idBoleta, idDeduccion);
        assertTrue(result.isEmpty());
    }

    @Test
    void listarTodosReturnsListOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaDeduccion entity = new BoletaDeduccion();
        BoletaDeduccionDTO dto = new BoletaDeduccionDTO(1L, 2L, 100.0);
        List<BoletaDeduccion> entities = List.of(entity);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(entities));
        when(mapper.toDTO(entity)).thenReturn(dto);
        List<BoletaDeduccionDTO> result = service.listarTodos(pageable);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void actualizarThrowsExceptionForNegativeMonto() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        BoletaDeduccionRequest request = new BoletaDeduccionRequest(1L, 2L, -100.0);
        BoletaDeduccion entidad = new BoletaDeduccion();
        when(repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))).thenReturn(Optional.of(entidad));
        Exception exception = assertThrows(IllegalArgumentException.class, () -> service.actualizar(idBoleta, idDeduccion, request));
        assertEquals("El monto de la deducción no puede ser negativo.", exception.getMessage());
    }

    @Test
    void actualizarThrowsExceptionWhenDeduccionNotFound() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        BoletaDeduccionRequest request = new BoletaDeduccionRequest(1L, 2L, 100.0);
        BoletaDeduccion entidad = new BoletaDeduccion();
        when(repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))).thenReturn(Optional.of(entidad));
        when(deduccionRepository.findById(idDeduccion)).thenReturn(Optional.empty());
        Exception exception = assertThrows(NoSuchElementException.class, () -> service.actualizar(idBoleta, idDeduccion, request));
        assertEquals("No se encontró la deducción con el ID proporcionado.", exception.getMessage());
    }

    @Test
    void actualizarUpdatesAndReturnsBoletaDeduccion() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        BoletaDeduccionRequest request = new BoletaDeduccionRequest(1L, 2L, 100.0);
        BoletaDeduccion entidad = new BoletaDeduccion();
        Deduccion deduccion = new Deduccion();
        BoletaDeduccion updatedEntity = new BoletaDeduccion();
        BoletaDeduccionDTO dto = new BoletaDeduccionDTO(1L, 2L, 100.0);
        when(repository.findById(new BoletaDeduccionId(idBoleta, idDeduccion))).thenReturn(Optional.of(entidad));
        when(deduccionRepository.findById(idDeduccion)).thenReturn(Optional.of(deduccion));
        when(repository.save(entidad)).thenReturn(updatedEntity);
        when(mapper.toDTO(updatedEntity)).thenReturn(dto);
        BoletaDeduccionDTO result = service.actualizar(idBoleta, idDeduccion, request);
        assertEquals(dto, result);
    }

    @Test
    void eliminarDeletesBoletaDeduccion() {
        Long idBoleta = 1L;
        Long idDeduccion = 2L;
        service.eliminar(idBoleta, idDeduccion);
        verify(repository).deleteById(new BoletaDeduccionId(idBoleta, idDeduccion));
    }
}
