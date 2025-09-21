package org.example.apprrhh.nomina.application;

import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.example.apprrhh.nomina.application.mapper.NominaMapper;
import org.example.apprrhh.nomina.domain.EstadoNomina;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.nomina.infrastructure.NominaException;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanillaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NominaServiceTest {
    @Mock NominaRepository nominaRepo;
    @Mock GrupoPlanillaRepository grupoRepo;
    @Mock TipoPagoRepository tipoPagoRepo;
    @Mock NominaMapper mapper;
    @Mock BoletaPagoRepository boletaRepo;
    @Mock PlantillaPlanillaRepository plantillaPlanillaRepository;
    @Mock
    FlujoAprobacionRepository flujoRepo;
    NominaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
//        service = new NominaService(
//            nominaRepo,
//            grupoRepo,
//            tipoPagoRepo,
//            mapper,
//            flujoRepo,
//            boletaRepo,
//            plantillaPlanillaRepository,
//            null // publisher, si es necesario puedes mockearlo también
//        );
    }

    @Test
    void crear_deberiaCrearNomina() {
        NominaRequest req = mock(NominaRequest.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        TipoPago tipoPago = mock(TipoPago.class);
        PlantillaPlanilla plantilla = mock(PlantillaPlanilla.class);
        Nomina nomina = mock(Nomina.class);
        NominaDTO dto = mock(NominaDTO.class);
        when(req.idGrupo()).thenReturn(1L);
        when(req.idTipoPago()).thenReturn(2L);
        when(req.idPlantillaPlanilla()).thenReturn(3L);
        when(req.periodo()).thenReturn("2024-01");
        when(req.idFlujoAprobacion()).thenReturn(1L);
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(grupo));
        when(tipoPagoRepo.findById(2L)).thenReturn(Optional.of(tipoPago));
        when(plantillaPlanillaRepository.findById(3L)).thenReturn(Optional.of(plantilla));
        when(mapper.toEntity(req)).thenReturn(nomina);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(grupo.getIdGrupoPlanilla()).thenReturn(1L);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(flujoRepo.findById(1L)).thenReturn(Optional.of(mock(org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion.class)));
        NominaDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(nomina).setGrupoPlanilla(grupo);
        verify(nomina).setTipoPago(tipoPago);
        verify(nomina).setEstado(EstadoNomina.BORRADOR);
        verify(nomina).setPlantillaPlanilla(plantilla);
        verify(nominaRepo).save(nomina);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiGrupoNoExiste() {
        NominaRequest req = mock(NominaRequest.class);
        when(req.idGrupo()).thenReturn(1L);
        when(grupoRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaException.class, () -> service.crear(req));
    }

    @Test
    void actualizar_deberiaActualizarNomina() {
        NominaRequest req = mock(NominaRequest.class);
        Nomina nomina = mock(Nomina.class);
        TipoPago tipoPago = mock(TipoPago.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        PlantillaPlanilla plantilla = mock(PlantillaPlanilla.class);
        NominaDTO dto = mock(NominaDTO.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(req.idTipoPago()).thenReturn(2L);
        when(tipoPagoRepo.findById(2L)).thenReturn(Optional.of(tipoPago));
        when(req.idGrupo()).thenReturn(3L);
        when(grupoRepo.findById(3L)).thenReturn(Optional.of(grupo));
        when(req.idPlantillaPlanilla()).thenReturn(4L);
        when(plantillaPlanillaRepository.findById(4L)).thenReturn(Optional.of(plantilla));
        when(mapper.toDTO(any())).thenReturn(dto);
        when(grupo.getIdGrupoPlanilla()).thenReturn(3L);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(req.periodo()).thenReturn("2024-01");
        when(req.fechaProceso()).thenReturn(LocalDate.now());
        when(req.idFlujoAprobacion()).thenReturn(1L);
        when(flujoRepo.findById(1L)).thenReturn(Optional.of(mock(org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion.class)));
        NominaDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
        verify(nomina).setGrupoPlanilla(grupo);
        verify(nomina).setTipoPago(tipoPago);
        verify(nomina).setPeriodo("2024-01");
        verify(nomina).setFechaProceso(any());
        verify(nomina).setPlantillaPlanilla(plantilla);
        verify(nominaRepo).save(nomina);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNominaNoExiste() {
        NominaRequest req = mock(NominaRequest.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void eliminar_deberiaEliminarNomina() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.BORRADOR);
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(false);
        service.eliminar(1L);
        verify(nominaRepo).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoEditable() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.APROBADA);
        assertThrows(NominaException.class, () -> service.eliminar(1L));
    }

    @Test
    void obtener_deberiaRetornarNomina() {
        Nomina nomina = mock(Nomina.class);
        NominaDTO dto = mock(NominaDTO.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(mapper.toDTO(nomina)).thenReturn(dto);
        assertEquals(dto, service.obtener(1L));
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(nominaRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NominaException.class, () -> service.obtener(1L));
    }

    @Test
    void listar_deberiaRetornarLista() {
        Nomina nomina = mock(Nomina.class);
        NominaDTO dto = mock(NominaDTO.class);
        when(nominaRepo.findAll()).thenReturn(List.of(nomina));
        when(mapper.toDTO(nomina)).thenReturn(dto);
        List<NominaDTO> result = service.listar();
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void generar_deberiaActualizarEstadoAPendiente() {
        Nomina nomina = mock(Nomina.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.BORRADOR);
        when(nomina.getGrupoPlanilla()).thenReturn(grupo);
        when(grupo.getIdGrupoPlanilla()).thenReturn(1L);
        // Simula que el grupo existe en el repositorio
        when(grupoRepo.findById(1L)).thenReturn(Optional.of(grupo));
        // Simula que el grupo tiene empleados (de tipo Empleado)
        java.util.Set<org.example.apprrhh.empleado.domain.Empleado> empleados = new java.util.HashSet<>();
        empleados.add(mock(org.example.apprrhh.empleado.domain.Empleado.class));
        when(grupo.getEmpleados()).thenReturn(empleados);
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(true);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(mapper.toDTO(nomina)).thenReturn(mock(NominaDTO.class));
        when(boletaRepo.findByNomina(1L)).thenReturn(List.of());
        NominaDTO result = service.generar(1L);
        assertNotNull(result);
        verify(nomina).setEstado(EstadoNomina.PENDIENTE);
    }

    @Test
    void aprobar_deberiaActualizarEstadoAAprobada() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.PENDIENTE);
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(true);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(mapper.toDTO(nomina)).thenReturn(mock(NominaDTO.class));
        when(boletaRepo.findByNomina(1L)).thenReturn(List.of());
        NominaDTO result = service.aprobar(1L);
        assertNotNull(result);
        verify(nomina).setEstado(EstadoNomina.APROBADA);
    }

    @Test
    void contabilizar_deberiaActualizarEstadoAContabilizada() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.APROBADA);
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(true);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(mapper.toDTO(nomina)).thenReturn(mock(NominaDTO.class));
        when(boletaRepo.findByNomina(1L)).thenReturn(List.of());
        NominaDTO result = service.contabilizar(1L);
        assertNotNull(result);
        verify(nomina).setEstado(EstadoNomina.CONTABILIZADA);
    }

    @Test
    void revertir_deberiaActualizarEstadoABorrador() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(nomina.getEstado()).thenReturn(EstadoNomina.APROBADA);
        when(nominaRepo.save(nomina)).thenReturn(nomina);
        when(mapper.toDTO(nomina)).thenReturn(mock(NominaDTO.class));
        when(boletaRepo.findByNomina(1L)).thenReturn(List.of());
        NominaDTO result = service.revertir(1L);
        assertNotNull(result);
        verify(nomina).setEstado(EstadoNomina.BORRADOR);
    }

    @Test
    void buscarPorPeriodo_deberiaRetornarLista() {
        Nomina nomina = mock(Nomina.class);
        NominaDTO dto = mock(NominaDTO.class);
        when(nominaRepo.findByPeriodoContainingIgnoreCase("2024")).thenReturn(List.of(nomina));
        when(mapper.toDTO(nomina)).thenReturn(dto);
        List<NominaDTO> result = service.buscarPorPeriodo("2024");
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void exportar_deberiaExportarPDF() {
        Nomina nomina = mock(Nomina.class);
        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(true);
        when(nomina.getIdNomina()).thenReturn(1L);
        when(nomina.getGrupoPlanilla()).thenReturn(grupo);
        when(grupo.getIdGrupoPlanilla()).thenReturn(2L);
        when(nomina.getPeriodo()).thenReturn("2024-01");
        when(nomina.getEstado()).thenReturn(EstadoNomina.BORRADOR);
        when(nomina.getFechaProceso()).thenReturn(LocalDate.now());
        byte[] result = service.exportar(1L, "pdf").bytes();
        assertNotNull(result);
    }

    @Test
    void exportar_deberiaLanzarExcepcionSiNoBoletas() {
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(boletaRepo.existsByNomina_IdNomina(1L)).thenReturn(false);
        assertThrows(NominaException.class, () -> service.exportar(1L, "pdf"));
    }
}
