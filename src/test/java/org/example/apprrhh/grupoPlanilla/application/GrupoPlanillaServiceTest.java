package org.example.apprrhh.grupoPlanilla.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaDTO;
import org.example.apprrhh.grupoPlanilla.application.dto.GrupoPlanillaRequest;
import org.example.apprrhh.grupoPlanilla.application.mapper.GrupoPlanillaMapper;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.example.apprrhh.grupoPlanilla.infrastructure.GrupoPlanillaException;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GrupoPlanillaServiceTest {
    @Mock
    private GrupoPlanillaRepository grupoRepo;
    @Mock
    private EmpleadoRepository empleadoRepo;
    @Mock
    private SucursalRepository sucursalRepo;
    @Mock
    private GrupoPlanillaMapper mapper;
    @InjectMocks
    private GrupoPlanillaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new GrupoPlanillaService(grupoRepo, empleadoRepo, sucursalRepo, mapper);
    }

    @Test
    void crear_deberiaCrearGrupoPlanilla() {
        GrupoPlanillaRequest request = mock(GrupoPlanillaRequest.class);
        when(request.idSucursal()).thenReturn(1L);
        when(request.nombre()).thenReturn("PlanillaTest");
        when(request.moneda()).thenReturn("PEN");
        when(request.reglasJson()).thenReturn(null);
        when(request.empleadosIds()).thenReturn(List.of(1L, 2L));
        Sucursal sucursal = mock(Sucursal.class);
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        Empleado emp1 = mock(Empleado.class);
        Empleado emp2 = mock(Empleado.class);
        when(sucursalRepo.findById(1L)).thenReturn(Optional.of(sucursal));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepo.findByIdEmpleadoList(List.of(1L, 2L))).thenReturn(List.of(emp1, emp2));
        when(grupoRepo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(grupoRepo.existsNombreBySucursal(1L, "PlanillaTest")).thenReturn(false);

        GrupoPlanillaDTO result = service.crear(request);
        verify(entity).setSucursal(sucursal);
        verify(entity).setEmpleados(anySet());
        verify(grupoRepo).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiSucursalNoExiste() {
        GrupoPlanillaRequest request = mock(GrupoPlanillaRequest.class);
        when(request.idSucursal()).thenReturn(99L);
        when(request.nombre()).thenReturn("PlanillaTest");
        when(sucursalRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(GrupoPlanillaException.class, () -> service.crear(request));
    }

    @Test
    void actualizar_deberiaActualizarGrupoPlanilla() {
        GrupoPlanillaRequest request = mock(GrupoPlanillaRequest.class);
        when(request.idSucursal()).thenReturn(1L);
        when(request.nombre()).thenReturn("PlanillaTest");
        when(request.moneda()).thenReturn("PEN");
        when(request.reglasJson()).thenReturn(null);
        when(request.empleadosIds()).thenReturn(List.of(1L, 2L));
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        Sucursal sucursal = mock(Sucursal.class);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(sucursalRepo.findById(1L)).thenReturn(Optional.of(sucursal));
        when(grupoRepo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(entity.getNombre()).thenReturn("PlanillaTest");
        when(entity.getSucursal()).thenReturn(sucursal);
        when(sucursal.getIdSucursal()).thenReturn(1L);
        when(empleadoRepo.findByIdEmpleadoList(List.of(1L, 2L))).thenReturn(List.of(mock(Empleado.class), mock(Empleado.class)));

        GrupoPlanillaDTO result = service.actualizar(1L, request);
        verify(entity).setSucursal(sucursal);
        verify(entity).setNombre("PlanillaTest");
        verify(entity).setEmpleados(anySet());
        verify(grupoRepo).save(entity);
        assertEquals(dto, result);
    }


    @Test
    void eliminar_deberiaEliminarGrupoPlanilla() {
        when(grupoRepo.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(grupoRepo).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(grupoRepo.existsById(1L)).thenReturn(false);
        assertThrows(GrupoPlanillaException.class, () -> service.eliminar(1L));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        GrupoPlanillaDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(grupoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(GrupoPlanillaException.class, () -> service.obtener(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<GrupoPlanillaDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void buscarPorNombre_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findByNombreContainingIgnoreCase("Planilla", pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<GrupoPlanillaDTO> result = service.buscarPorNombre("Planilla", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorSucursal_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findBySucursalId(1L, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<GrupoPlanillaDTO> result = service.listarPorSucursal(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorCiclo_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findByTipoCiclo(TipoCiclo.MENSUAL, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<GrupoPlanillaDTO> result = service.listarPorCiclo(TipoCiclo.MENSUAL, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void agregarEmpleados_deberiaAgregarEmpleados() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        Empleado emp1 = mock(Empleado.class);
        Empleado emp2 = mock(Empleado.class);
        Set<Empleado> empleadosSet = new HashSet<>();
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepo.findByIdEmpleadoList(List.of(1L, 2L))).thenReturn(List.of(emp1, emp2));
        when(entity.getEmpleados()).thenReturn(empleadosSet);
        when(grupoRepo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        GrupoPlanillaDTO result = service.agregarEmpleados(1L, List.of(1L, 2L));
        verify(entity).getEmpleados();
        verify(grupoRepo).save(entity);
        assertEquals(dto, result);
        assertTrue(empleadosSet.contains(emp1));
        assertTrue(empleadosSet.contains(emp2));
    }

    @Test
    void quitarEmpleados_deberiaQuitarEmpleados() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        Empleado emp1 = mock(Empleado.class);
        Empleado emp2 = mock(Empleado.class);
        Set<Empleado> actuales = new HashSet<>(List.of(emp1, emp2));
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(empleadoRepo.findByIdEmpleadoList(List.of(1L, 2L))).thenReturn(List.of(emp1, emp2));
        when(entity.getEmpleados()).thenReturn(actuales);
        when(grupoRepo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        GrupoPlanillaDTO result = service.quitarEmpleados(1L, List.of(1L, 2L));
        verify(entity).getEmpleados();
        verify(grupoRepo).save(entity);
        assertEquals(dto, result);
        assertFalse(actuales.contains(emp1));
        assertFalse(actuales.contains(emp2));
    }

    @Test
    void listarEmpleadosIds_deberiaRetornarLista() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        Empleado emp1 = mock(Empleado.class);
        Empleado emp2 = mock(Empleado.class);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getEmpleados()).thenReturn(new HashSet<>(List.of(emp1, emp2)));
        when(emp1.getIdEmpleado()).thenReturn(1L);
        when(emp2.getIdEmpleado()).thenReturn(2L);
        List<Long> result = service.listarEmpleadosIds(1L);
        assertEquals(Set.of(1L, 2L), new HashSet<>(result));
    }

    @Test
    void validarReglas_deberiaValidarJson() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getReglasJson()).thenReturn("{}");
        Map<String, Object> result = service.validarReglas(1L);
        assertTrue((Boolean) result.get("valido"));
        assertEquals(1L, result.get("idGrupo"));
    }

    @Test
    void actualizarReglas_deberiaActualizarJson() {
        GrupoPlanilla entity = mock(GrupoPlanilla.class);
        GrupoPlanillaDTO dto = mock(GrupoPlanillaDTO.class);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(entity));
        when(grupoRepo.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        GrupoPlanillaDTO result = service.actualizarReglas(1L, "{}");
        verify(entity).setReglasJson("{}");
        verify(grupoRepo).save(entity);
        assertEquals(dto, result);
    }
}
