package org.example.apprrhh.empleadoGrupo.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoRequest;
import org.example.apprrhh.empleadoGrupo.application.mapper.EmpleadoGrupoMapper;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoRepository;
import org.example.apprrhh.empleadoGrupo.infrastructure.EmpleadoGrupoException;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleadoGrupoServiceTest {
    @Mock
    private EmpleadoGrupoRepository repo;
    @Mock
    private EmpleadoRepository empleadoRepo;
    @Mock
    private GrupoPlanillaRepository grupoRepo;
    @Mock
    private EmpleadoGrupoMapper mapper;
    @InjectMocks
    private EmpleadoGrupoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void asignar_deberiaAsignarCorrectamente() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        Empleado empleado = mock(Empleado.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        EmpleadoGrupo saved = mock(EmpleadoGrupo.class);
        EmpleadoGrupoDTO dto = mock(EmpleadoGrupoDTO.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.idGrupo()).thenReturn(2L);
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2023,1,1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2023,12,31));
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(grupoRepo.findById(2L)).thenReturn(Optional.of(grupo));
        when(mapper.toEntity(req)).thenReturn(entity);
        doNothing().when(entity).setEmpleado(empleado);
        doNothing().when(entity).setGrupoPlanilla(grupo);
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(repo.findByEmpleadoId(eq(1L), any(Pageable.class))).thenReturn(Page.empty());
        EmpleadoGrupoDTO result = service.asignar(req);
        assertEquals(dto, result);
    }

    @Test
    void asignar_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.empty());
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.asignar(req));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void asignar_deberiaLanzarExcepcionSiGrupoNoExiste() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        Empleado empleado = mock(Empleado.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.idGrupo()).thenReturn(2L);
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(grupoRepo.findById(2L)).thenReturn(Optional.empty());
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.asignar(req));
        assertTrue(ex.getMessage().contains("Grupo de planilla no encontrado"));
    }

    @Test
    void asignar_deberiaLanzarExcepcionSiFechasInvalidas() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        Empleado empleado = mock(Empleado.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        when(req.idEmpleado()).thenReturn(1L);
        when(req.idGrupo()).thenReturn(2L);
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2023,2,1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2023,1,1));
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(grupoRepo.findById(2L)).thenReturn(Optional.of(grupo));
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.asignar(req));
        assertTrue(ex.getMessage().contains("fin no puede ser anterior"));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        EmpleadoGrupoDTO dto = mock(EmpleadoGrupoDTO.class);
        Page<EmpleadoGrupo> page = new PageImpl<>(List.of(entity));
        when(repo.findByEmpleadoId(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoGrupoDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorGrupo_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        EmpleadoGrupoDTO dto = mock(EmpleadoGrupoDTO.class);
        Page<EmpleadoGrupo> page = new PageImpl<>(List.of(entity));
        when(repo.findByGrupoId(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoGrupoDTO> result = service.listarPorGrupo(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void eliminar_deberiaEliminarCorrectamente() {
        EmpleadoGrupoId id = new EmpleadoGrupoId(1L, 2L);
        when(repo.existsById(id)).thenReturn(true);
        doNothing().when(repo).deleteById(id);
        service.eliminar(1L, 2L);
        verify(repo).deleteById(id);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        EmpleadoGrupoId id = new EmpleadoGrupoId(1L, 2L);
        when(repo.existsById(id)).thenReturn(false);
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.eliminar(1L, 2L));
        assertTrue(ex.getMessage().contains("Asignación no encontrada"));
    }

    @Test
    void listarTodo_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        EmpleadoGrupoDTO dto = mock(EmpleadoGrupoDTO.class);
        Page<EmpleadoGrupo> page = new PageImpl<>(List.of(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoGrupoDTO> result = service.listarTodo(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void update_deberiaActualizarCorrectamente() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        EmpleadoGrupoId id = new EmpleadoGrupoId(1L, 2L);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        Empleado empleado = mock(Empleado.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        EmpleadoGrupo saved = mock(EmpleadoGrupo.class);
        EmpleadoGrupoDTO dto = mock(EmpleadoGrupoDTO.class);
        when(repo.findById(id)).thenReturn(Optional.of(entity));
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2023,1,1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2023,12,31));
        when(empleadoRepo.findById(1L)).thenReturn(Optional.of(empleado));
        when(grupoRepo.findById(2L)).thenReturn(Optional.of(grupo));
        doNothing().when(entity).setVigenteDesde(LocalDate.of(2023,1,1));
        doNothing().when(entity).setVigenteHasta(LocalDate.of(2023,12,31));
        doNothing().when(entity).setEmpleado(empleado);
        doNothing().when(entity).setGrupoPlanilla(grupo);
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        EmpleadoGrupoDTO result = service.update(1L, 2L, req);
        assertEquals(dto, result);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        EmpleadoGrupoId id = new EmpleadoGrupoId(1L, 2L);
        when(repo.findById(id)).thenReturn(Optional.empty());
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.update(1L, 2L, req));
        assertTrue(ex.getMessage().contains("Asignación no encontrada"));
    }

    @Test
    void update_deberiaLanzarExcepcionSiFechasInvalidas() {
        EmpleadoGrupoRequest req = mock(EmpleadoGrupoRequest.class);
        EmpleadoGrupoId id = new EmpleadoGrupoId(1L, 2L);
        EmpleadoGrupo entity = mock(EmpleadoGrupo.class);
        when(repo.findById(id)).thenReturn(Optional.of(entity));
        when(req.vigenteDesde()).thenReturn(LocalDate.of(2023,2,1));
        when(req.vigenteHasta()).thenReturn(LocalDate.of(2023,1,1));
        EmpleadoGrupoException ex = assertThrows(EmpleadoGrupoException.class, () -> service.update(1L, 2L, req));
        assertTrue(ex.getMessage().contains("fin no puede ser anterior"));
    }
}
