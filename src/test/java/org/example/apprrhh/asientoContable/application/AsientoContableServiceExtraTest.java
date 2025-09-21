package org.example.apprrhh.asientoContable.application;

import org.example.apprrhh.asientoContable.application.dto.AsientoContableDTO;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableRequest;
import org.example.apprrhh.asientoContable.application.mapper.AsientoContableMapper;
import org.example.apprrhh.asientoContable.domain.AsientoContable;
import org.example.apprrhh.asientoContable.domain.AsientoContableRepository;
import org.example.apprrhh.asientoContable.infrastructure.AsientoContableException;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContableRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AsientoContableServiceExtraTest {


    @Test
    void crearShouldSaveAsientoAndReturnDTO() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);

        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);

        AsientoContableRequest request = new AsientoContableRequest("Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 1L);
        ComprobanteContable comprobante = new ComprobanteContable();
        comprobante.setIdComprobante(1L);
        AsientoContable asiento = new AsientoContable();
        asiento.setDebe(BigDecimal.valueOf(100));
        asiento.setComprobante(comprobante);
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comprobante));
        when(mapper.toEntity(request)).thenReturn(asiento);
        when(repository.save(asiento)).thenReturn(asiento);
        when(repository.findAllByComprobante(anyLong(), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of()));
        when(mapper.toDTO(asiento)).thenReturn(new AsientoContableDTO(1L, "Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 1L));

        assertNotNull(service.crear(request));
        verify(repository).save(asiento);
    }

    @Test
    void crearShouldThrowExceptionWhenDebeAndHaberAreZero() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);

        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);

        AsientoContableRequest request = new AsientoContableRequest("Cuenta1", BigDecimal.ZERO, BigDecimal.ZERO, "Glosa", 1L);
        ComprobanteContable comprobante = new ComprobanteContable();
        comprobante.setIdComprobante(1L);
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comprobante));


        AsientoContableException exception = assertThrows(AsientoContableException.class, () -> service.crear(request));
        assertEquals("Debe y haber no pueden ser ambos cero", exception.getMessage());
    }

    @Test
    void eliminarShouldDeleteAsientoAndRecalculateBalance() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);

        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);

        AsientoContable asiento = new AsientoContable();
        ComprobanteContable comprobante = new ComprobanteContable();
        comprobante.setIdComprobante(1L);
        asiento.setComprobante(comprobante);

        when(repository.findById(1L)).thenReturn(Optional.of(asiento));
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comprobante));
        when(repository.findAllByComprobante(anyLong(), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of()));

        service.eliminar(1L);

        verify(repository).deleteById(1L);
        verify(comprobanteRepository).save(comprobante);
    }

    @Test
    void listarPorComprobanteShouldReturnPagedResults() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);

        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);

        ComprobanteContable comprobante = new ComprobanteContable();
        comprobante.setIdComprobante(1L);
        AsientoContable asiento = new AsientoContable();
        asiento.setComprobante(comprobante);

        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comprobante));
        when(repository.findByComprobante(1L, Pageable.unpaged())).thenReturn(new PageImpl<>(List.of(asiento)));
        when(mapper.toDTO(asiento)).thenReturn(new AsientoContableDTO(1L, "Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 2L));

        Page<AsientoContableDTO> result = service.listarPorComprobante(1L, Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
        verify(repository).findByComprobante(1L, Pageable.unpaged());
    }


    @Test
    void listarPorComprobanteReturnsMappedPage() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);
        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);
        Pageable pageable = PageRequest.of(0, 10);
        ComprobanteContable comp = new ComprobanteContable();
        comp.setIdComprobante(1L);
        AsientoContable asiento = new AsientoContable();
        asiento.setComprobante(comp);
        Page<AsientoContable> page = new PageImpl<>(List.of(asiento));
        AsientoContableDTO dto = new AsientoContableDTO(1L, "Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 2L);
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comp));
        when(repository.findByComprobante(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(asiento)).thenReturn(dto);
        Page<AsientoContableDTO> result = service.listarPorComprobante(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertSame(dto, result.getContent().getFirst());
    }

    @Test
    void exportarPdfPorComprobanteReturnsNonEmptyPdf() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);
        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);
        Pageable pageable = PageRequest.of(0, 10);
        ComprobanteContable comp = new ComprobanteContable();
        comp.setIdComprobante(1L);
        comp.setNumero("C-001");
        comp.setEstado(null);
        AsientoContable asiento = new AsientoContable();
        asiento.setIdAsientoContable(1L);
        asiento.setCuenta("Cuenta1");
        asiento.setDebe(BigDecimal.valueOf(100));
        asiento.setHaber(BigDecimal.ZERO);
        asiento.setGlosa("Glosa");
        asiento.setComprobante(comp);
        Page<AsientoContable> page = new PageImpl<>(List.of(asiento));
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(comp));
        when(repository.findAllByComprobante(1L, pageable)).thenReturn(page);
        byte[] pdf = service.exportarPdfPorComprobante(1L, pageable);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void obtenerPorIdReturnsMappedDTO() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);
        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);
        AsientoContable asiento = new AsientoContable();
        asiento.setIdAsientoContable(1L);
        AsientoContableDTO dto = new AsientoContableDTO(1L, "Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 2L);
        when(repository.findById(1L)).thenReturn(Optional.of(asiento));
        when(mapper.toDTO(asiento)).thenReturn(dto);
        AsientoContableDTO result = service.obtenerPorId(1L);
        assertSame(dto, result);
    }

    @Test
    void actualizarShouldUpdateAndReturnDTO() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);
        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);
        AsientoContable existente = new AsientoContable();
        existente.setIdAsientoContable(1L);
        existente.setDebe(BigDecimal.valueOf(100));
        existente.setHaber(BigDecimal.valueOf(100));
        existente.setCuenta("Cuenta1");
        existente.setGlosa("Glosa");
        ComprobanteContable comp = new ComprobanteContable();
        comp.setIdComprobante(2L);
        existente.setComprobante(comp);
        AsientoContableRequest request = new AsientoContableRequest("Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 2L);
        AsientoContableDTO dto = new AsientoContableDTO(1L, "Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 2L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        when(comprobanteRepository.findById(2L)).thenReturn(Optional.of(comp));
        Page<AsientoContable> page = new PageImpl<>(List.of(existente));
        when(repository.findAllByComprobante(eq(2L), any(Pageable.class))).thenReturn(page);
        AsientoContableDTO result = service.actualizar(1L, request);
        assertSame(dto, result);
    }

    @Test
    void actualizarThrowsIfComprobanteChanged() {
        AsientoContableRepository repository = mock(AsientoContableRepository.class);
        ComprobanteContableRepository comprobanteRepository = mock(ComprobanteContableRepository.class);
        AsientoContableMapper mapper = mock(AsientoContableMapper.class);
        AsientoContableService service = new AsientoContableService(repository, comprobanteRepository, mapper);
        AsientoContable existente = new AsientoContable();
        existente.setIdAsientoContable(1L);
        ComprobanteContable comp = new ComprobanteContable();
        comp.setIdComprobante(2L);
        existente.setComprobante(comp);
        AsientoContableRequest request = new AsientoContableRequest("Cuenta1", BigDecimal.valueOf(100), BigDecimal.ZERO, "Glosa", 1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        AsientoContableException ex = assertThrows(AsientoContableException.class, () -> service.actualizar(1L, request));
        System.out.println("Mensaje real de la excepción: '" + ex.getMessage() + "'");
        assertTrue(ex.getMessage().contains("No se permite cambiar el comprobante del asiento"));
    }
}
