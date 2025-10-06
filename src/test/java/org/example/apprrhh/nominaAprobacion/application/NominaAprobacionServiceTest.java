package org.example.apprrhh.nominaAprobacion.application;

import org.example.apprrhh.auth.domain.UsuarioRepository;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionDTO;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionRequest;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionUpdateRequest;
import org.example.apprrhh.nominaAprobacion.application.mapper.NominaAprobacionMapper;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacion;
import org.example.apprrhh.nominaAprobacion.domain.NominaAprobacionRepository;
import org.example.apprrhh.nominaAprobacion.infrastructure.NominaAprobacionException;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujoRepository;
import org.example.apprrhh.auth.domain.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NominaAprobacionServiceTest {
    @Mock NominaAprobacionRepository repository;
    @Mock NominaRepository nominaRepository;
    @Mock PasoFlujoRepository pasoFlujoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock NominaAprobacionMapper mapper;
    NominaAprobacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new NominaAprobacionService(repository, nominaRepository, pasoFlujoRepository, usuarioRepository, mapper);
    }

    @Test
    void crear_deberiaCrearAprobacion() {
        NominaAprobacionRequest req = mock(NominaAprobacionRequest.class);
        Nomina nomina = mock(Nomina.class);
        PasoFlujo paso = mock(PasoFlujo.class);
        Usuario usuario = mock(Usuario.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        NominaAprobacion entity = mock(NominaAprobacion.class);
        doNothing().when(entity).setNomina(any(Nomina.class));
        doNothing().when(entity).setPaso(any(PasoFlujo.class));
        doNothing().when(entity).setUsuario(any(Usuario.class));
        when(req.idNomina()).thenReturn(1L);
        when(req.idPaso()).thenReturn(2L);
        when(req.idUsuario()).thenReturn(3L);
        when(nominaRepository.findById(1L)).thenReturn(Optional.of(nomina));
        when(pasoFlujoRepository.findById(2L)).thenReturn(Optional.of(paso));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(repository.existsByNomina_IdNominaAndPaso_IdPaso(1L, 2L)).thenReturn(false);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        // Verificar que entity no es null antes de usarlo
        assertNotNull(mapper.toEntity(req), "El mapper.toEntity(req) está devolviendo null");
        NominaAprobacionDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(entity).setNomina(nomina);
        verify(entity).setPaso(paso);
        verify(entity).setUsuario(usuario);
        verify(repository).save(entity);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiNominaNoExiste() {
        NominaAprobacionRequest req = mock(NominaAprobacionRequest.class);
        when(req.idNomina()).thenReturn(1L);
        when(req.idPaso()).thenReturn(2L);
        when(req.idUsuario()).thenReturn(3L);
        when(nominaRepository.findById(1L)).thenReturn(Optional.empty());
        when(pasoFlujoRepository.findById(2L)).thenReturn(Optional.of(mock(PasoFlujo.class)));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(mock(Usuario.class)));
        when(repository.existsByNomina_IdNominaAndPaso_IdPaso(1L, 2L)).thenReturn(false);
        assertThrows(NominaAprobacionException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiPasoNoExiste() {
        NominaAprobacionRequest req = mock(NominaAprobacionRequest.class);
        when(req.idNomina()).thenReturn(1L);
        when(req.idPaso()).thenReturn(2L);
        when(req.idUsuario()).thenReturn(3L);
        when(nominaRepository.findById(1L)).thenReturn(Optional.of(mock(Nomina.class)));
        when(pasoFlujoRepository.findById(2L)).thenReturn(Optional.empty());
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(mock(Usuario.class)));
        when(repository.existsByNomina_IdNominaAndPaso_IdPaso(1L, 2L)).thenReturn(false);
        assertThrows(NominaAprobacionException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiUsuarioNoExiste() {
        NominaAprobacionRequest req = mock(NominaAprobacionRequest.class);
        when(req.idNomina()).thenReturn(1L);
        when(req.idPaso()).thenReturn(2L);
        when(req.idUsuario()).thenReturn(3L);
        when(nominaRepository.findById(1L)).thenReturn(Optional.of(mock(Nomina.class)));
        when(pasoFlujoRepository.findById(2L)).thenReturn(Optional.of(mock(PasoFlujo.class)));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.empty());
        when(repository.existsByNomina_IdNominaAndPaso_IdPaso(1L, 2L)).thenReturn(false);
        assertThrows(NominaAprobacionException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiYaExisteAprobacion() {
        NominaAprobacionRequest req = mock(NominaAprobacionRequest.class);
        when(req.idNomina()).thenReturn(1L);
        when(req.idPaso()).thenReturn(2L);
        when(req.idUsuario()).thenReturn(3L);
        when(nominaRepository.findById(1L)).thenReturn(Optional.of(mock(Nomina.class)));
        when(pasoFlujoRepository.findById(2L)).thenReturn(Optional.of(mock(PasoFlujo.class)));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(mock(Usuario.class)));
        when(repository.existsByNomina_IdNominaAndPaso_IdPaso(1L, 2L)).thenReturn(true);
        assertThrows(NominaAprobacionException.class, () -> service.crear(req));
    }

    @Test
    void actualizar_deberiaActualizarAprobacion() {
        NominaAprobacionUpdateRequest update = mock(NominaAprobacionUpdateRequest.class);
        NominaAprobacion entity = mock(NominaAprobacion.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateFromRequest(update, entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        NominaAprobacionDTO result = service.actualizar(1L, update);
        assertEquals(dto, result);
        verify(mapper).updateFromRequest(any(NominaAprobacionUpdateRequest.class), eq(entity));
        verify(entity).setFecha(any(LocalDateTime.class));
        verify(repository).save(entity);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        NominaAprobacionUpdateRequest update = mock(NominaAprobacionUpdateRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaAprobacionException.class, () -> service.actualizar(1L, update));
    }

    @Test
    void eliminar_deberiaEliminarAprobacion() {
        NominaAprobacion entity = mock(NominaAprobacion.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaAprobacionException.class, () -> service.eliminar(1L));
    }

    @Test
    void obtenerPorId_deberiaRetornarAprobacion() {
        NominaAprobacion entity = mock(NominaAprobacion.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        assertEquals(dto, service.obtenerPorId(1L));
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaAprobacionException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        NominaAprobacion entity = mock(NominaAprobacion.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<NominaAprobacion> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<NominaAprobacionDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorNomina_deberiaRetornarPagina() {
        NominaAprobacion entity = mock(NominaAprobacion.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<NominaAprobacion> page = new PageImpl<>(List.of(entity));
        when(repository.findByNomina_IdNomina(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<NominaAprobacionDTO> result = service.listarPorNomina(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorUsuarioYFecha_deberiaRetornarPagina() {
        NominaAprobacion entity = mock(NominaAprobacion.class);
        NominaAprobacionDTO dto = mock(NominaAprobacionDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.now().minusDays(10);
        LocalDateTime hasta = LocalDateTime.now();
        Page<NominaAprobacion> page = new PageImpl<>(List.of(entity));
        when(repository.findByUsuario_IdUsuarioAndFechaBetween(1L, desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<NominaAprobacionDTO> result = service.filtrarPorUsuarioYFecha(1L, desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorUsuarioYFecha_deberiaLanzarExcepcionSiFechasInvalidas() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.now();
        LocalDateTime hasta = LocalDateTime.now().minusDays(10);
        assertThrows(NominaAprobacionException.class, () -> service.filtrarPorUsuarioYFecha(1L, desde, hasta, pageable));
    }
}
