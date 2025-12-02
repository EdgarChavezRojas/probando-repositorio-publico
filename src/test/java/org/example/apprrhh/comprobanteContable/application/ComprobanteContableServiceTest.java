package org.example.apprrhh.comprobanteContable.application;

import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableDTO;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableRequest;
import org.example.apprrhh.comprobanteContable.application.mapper.ComprobanteContableMapper;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContableRepository;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.example.apprrhh.comprobanteContable.infrastructure.ComprobanteContableException;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComprobanteContableServiceTest {
    @Mock
    private ComprobanteContableRepository repository;
    @Mock
    private ComprobanteContableMapper mapper;
    @Mock
    private NominaRepository nominaRepository;
    @InjectMocks
    private ComprobanteContableService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearComprobante() {
        ComprobanteContableRequest request = mock(ComprobanteContableRequest.class);
        Nomina nomina = mock(Nomina.class);
        ComprobanteContable entity = mock(ComprobanteContable.class);
        ComprobanteContable saved = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);

        when(request.idNomina()).thenReturn(1L);
        when(request.totalDebito()).thenReturn(BigDecimal.TEN);
        when(request.totalCredito()).thenReturn(BigDecimal.TEN);
        when(nominaRepository.findById(1L)).thenReturn(Optional.of(nomina));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);

        ComprobanteContableDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setNomina(nomina);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiNoBalanceado() {
        ComprobanteContableRequest request = mock(ComprobanteContableRequest.class);
        when(request.totalDebito()).thenReturn(BigDecimal.TEN);
        when(request.totalCredito()).thenReturn(BigDecimal.ONE);
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("no está balanceado"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiNominaNoExiste() {
        ComprobanteContableRequest request = mock(ComprobanteContableRequest.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.totalDebito()).thenReturn(BigDecimal.TEN);
        when(request.totalCredito()).thenReturn(BigDecimal.TEN);
        when(nominaRepository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.crear(request));
        assertTrue(ex.getMessage().contains("No existe nómina"));
    }

    @Test
    void actualizar_deberiaActualizarComprobante() {
        ComprobanteContableRequest request = mock(ComprobanteContableRequest.class);
        ComprobanteContable existente = mock(ComprobanteContable.class);
        ComprobanteContable saved = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        when(request.totalDebito()).thenReturn(BigDecimal.TEN);
        when(request.totalCredito()).thenReturn(BigDecimal.TEN);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        ComprobanteContableDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        ComprobanteContableRequest request = mock(ComprobanteContableRequest.class);
        when(request.totalDebito()).thenReturn(BigDecimal.TEN);
        when(request.totalCredito()).thenReturn(BigDecimal.TEN);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.actualizar(1L, request));
        assertTrue(ex.getMessage().contains("No existe comprobante"));
    }

    @Test
    void eliminar_deberiaEliminar() {
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void listar_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        Page<ComprobanteContable> page = new PageImpl<>(List.of(comprobante));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(comprobante)).thenReturn(dto);
        Page<ComprobanteContableDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorEstado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        Page<ComprobanteContable> page = new PageImpl<>(List.of(comprobante));
        when(repository.findByEstado(EstadoComprobante.EMITIDO, pageable)).thenReturn(page);
        when(mapper.toDTO(comprobante)).thenReturn(dto);
        Page<ComprobanteContableDTO> result = service.filtrarPorEstado(EstadoComprobante.EMITIDO, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorFecha_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        Page<ComprobanteContable> page = new PageImpl<>(List.of(comprobante));
        LocalDate desde = LocalDate.now().minusDays(1);
        LocalDate hasta = LocalDate.now();
        when(repository.findByFechaBetween(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(comprobante)).thenReturn(dto);
        Page<ComprobanteContableDTO> result = service.filtrarPorFecha(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void filtrarPorFecha_deberiaLanzarExcepcionSiDesdeMayorQueHasta() {
        Pageable pageable = mock(Pageable.class);
        LocalDate desde = LocalDate.now();
        LocalDate hasta = LocalDate.now().minusDays(1);
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.filtrarPorFecha(desde, hasta, pageable));
        assertTrue(ex.getMessage().contains("La fecha 'desde' no puede ser posterior"));
    }

    @Test
    void filtrarPorNomina_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        Page<ComprobanteContable> page = new PageImpl<>(List.of(comprobante));
        when(repository.findByIdNomina(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(comprobante)).thenReturn(dto);
        Page<ComprobanteContableDTO> result = service.filtrarPorNomina(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void revertir_deberiaRevertirComprobante() {
        ComprobanteContable original = mock(ComprobanteContable.class);
        ComprobanteContable reversa = mock(ComprobanteContable.class);
        ComprobanteContableDTO dto = mock(ComprobanteContableDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(original.getEstado()).thenReturn(EstadoComprobante.EMITIDO);
        when(original.getNomina()).thenReturn(mock(Nomina.class));
        when(original.getNumero()).thenReturn("123");
        when(original.getTotalDebito()).thenReturn(BigDecimal.TEN);
        when(original.getTotalCredito()).thenReturn(BigDecimal.TEN);
        when(repository.save(any())).thenReturn(reversa);
        when(mapper.toDTO(reversa)).thenReturn(dto);
        ComprobanteContableDTO result = service.revertir(1L);
        assertEquals(dto, result);
    }

    @Test
    void revertir_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.revertir(1L));
        assertTrue(ex.getMessage().contains("No existe comprobante"));
    }

    @Test
    void revertir_deberiaLanzarExcepcionSiYaAnulado() {
        ComprobanteContable original = mock(ComprobanteContable.class);
        when(repository.findById(1L)).thenReturn(Optional.of(original));
        when(original.getEstado()).thenReturn(EstadoComprobante.ANULADO);
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.revertir(1L));
        assertTrue(ex.getMessage().contains("ya está anulado"));
    }

    @Test
    void estaBalanceado_deberiaRetornarTrueSiBalanceado() {
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        when(repository.findById(1L)).thenReturn(Optional.of(comprobante));
        when(comprobante.getTotalDebito()).thenReturn(BigDecimal.TEN);
        when(comprobante.getTotalCredito()).thenReturn(BigDecimal.TEN);
        assertTrue(service.estaBalanceado(1L));
    }

    @Test
    void estaBalanceado_deberiaRetornarFalseSiNoBalanceado() {
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        when(repository.findById(1L)).thenReturn(Optional.of(comprobante));
        when(comprobante.getTotalDebito()).thenReturn(BigDecimal.TEN);
        when(comprobante.getTotalCredito()).thenReturn(BigDecimal.ONE);
        assertFalse(service.estaBalanceado(1L));
    }

    @Test
    void estaBalanceado_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(ComprobanteContableException.class, () -> service.estaBalanceado(1L));
        assertTrue(ex.getMessage().contains("No existe comprobante"));
    }



    // No se testea el PDF generado, solo que no lance excepción si hay comprobantes
    @Test
    void exportarComprobantesPorNomina_deberiaGenerarPDF() {
        Pageable pageable = mock(Pageable.class);
        ComprobanteContable comprobante = mock(ComprobanteContable.class);
        when(comprobante.getNumero()).thenReturn("123");
        when(comprobante.getFecha()).thenReturn(LocalDate.now());
        when(comprobante.getTotalDebito()).thenReturn(BigDecimal.TEN);
        when(comprobante.getTotalCredito()).thenReturn(BigDecimal.TEN);
        when(comprobante.getEstado()).thenReturn(EstadoComprobante.EMITIDO);
        Page<ComprobanteContable> page = new PageImpl<>(List.of(comprobante));
        when(repository.findByIdNomina(1L, pageable)).thenReturn(page);

        // Mock Nomina y sus entidades relacionadas
        Nomina nomina = mock(Nomina.class);
        when(nomina.getIdNomina()).thenReturn(1L);
        when(nomina.getPeriodo()).thenReturn("2025-10");
        when(nomina.getEstado()).thenReturn(org.example.apprrhh.nomina.domain.EstadoNomina.APROBADA);
        when(nomina.getFechaProceso()).thenReturn(LocalDate.now());

        GrupoPlanilla grupo = mock(GrupoPlanilla.class);
        when(grupo.getNombre()).thenReturn("Grupo A");
        when(grupo.getDescripcion()).thenReturn("Desc grupo");
        var sucursal = mock(org.example.apprrhh.sucursal.domain.Sucursal.class);
        when(sucursal.getNombre()).thenReturn("Sucursal 1");
        when(sucursal.getDireccion()).thenReturn("Calle 123");
        when(sucursal.getCiudad()).thenReturn("Ciudad X");
        when(sucursal.getPais()).thenReturn("País Y");
        when(grupo.getSucursal()).thenReturn(sucursal);
        when(grupo.getMoneda()).thenReturn("USD");
        when(grupo.getTipoCiclo()).thenReturn(org.example.apprrhh.grupoPlanilla.domain.TipoCiclo.MENSUAL);
        when(nomina.getGrupoPlanilla()).thenReturn(grupo);

        TipoPago tipoPago = mock(TipoPago.class);
        when(tipoPago.getNombre()).thenReturn("Pago Mensual");
        when(tipoPago.getDescripcion()).thenReturn("Pago por mes");
        when(nomina.getTipoPago()).thenReturn(tipoPago);

        PlantillaPlanilla plantilla = mock(PlantillaPlanilla.class);
        when(plantilla.getNombre()).thenReturn("Plantilla 1");
        when(plantilla.getDescripcion()).thenReturn("Plantilla estándar");
        when(nomina.getPlantillaPlanilla()).thenReturn(plantilla);

        FlujoAprobacion flujo = mock(FlujoAprobacion.class);
        when(flujo.getNombre()).thenReturn("Aprobación Rápida");
        when(flujo.getDescripcion()).thenReturn("Flujo simple");
        when(nomina.getFlujoAprobacion()).thenReturn(flujo);

        when(nominaRepository.findById(1L)).thenReturn(java.util.Optional.of(nomina));

        byte[] pdf = service.exportarComprobantesPorNomina(1L, pageable);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }
}
