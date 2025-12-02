package org.example.apprrhh.comprobanteContable.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableDTO;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableRequest;
import org.example.apprrhh.comprobanteContable.application.mapper.ComprobanteContableMapper;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContable;
import org.example.apprrhh.comprobanteContable.domain.ComprobanteContableRepository;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.example.apprrhh.comprobanteContable.infrastructure.ComprobanteContableException;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ComprobanteContableService {
    private final ComprobanteContableRepository repository;
    private final ComprobanteContableMapper mapper;
    private final NominaRepository nominaRepository;

    @Transactional
    public ComprobanteContableDTO crear(ComprobanteContableRequest request) {
        validarRequest(request);

        Nomina nomina = nominaRepository.findById(request.idNomina())
                .orElseThrow(() -> new ComprobanteContableException("No existe nómina con ID " + request.idNomina()));

        ComprobanteContable entity = mapper.toEntity(request);
        entity.setNomina(nomina);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public ComprobanteContableDTO actualizar(Long id, ComprobanteContableRequest request) {
        validarRequest(request);

        ComprobanteContable existente = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException("No existe comprobante con ID " + id));

        mapper.updateFromRequest(request, existente);

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<ComprobanteContableDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ComprobanteContableDTO> filtrarPorEstado(EstadoComprobante estado, Pageable pageable) {
        return repository.findByEstado(estado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ComprobanteContableDTO> filtrarPorFecha(LocalDate desde, LocalDate hasta, Pageable pageable) {
        if (desde.isAfter(hasta)) {
            throw new ComprobanteContableException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        return repository.findByFechaBetween(desde, hasta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ComprobanteContableDTO> filtrarPorNomina(Long idNomina, Pageable pageable) {
        return repository.findByNomina_IdNomina(idNomina, pageable).map(mapper::toDTO);
    }

    @Transactional
    public ComprobanteContableDTO revertir(Long id) {
        ComprobanteContable original = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException("No existe comprobante con ID " + id));

        if (original.getEstado() == EstadoComprobante.ANULADO) {
            throw new ComprobanteContableException("El comprobante ya está anulado");
        }

        original.setEstado(EstadoComprobante.ANULADO);

        ComprobanteContable reversa = ComprobanteContable.builder()
                .nomina(original.getNomina())
                .numero(original.getNumero() + "-REV")
                .fecha(LocalDate.now())
                .totalDebito(original.getTotalCredito()) // se invierten
                .totalCredito(original.getTotalDebito())
                .estado(EstadoComprobante.EMITIDO)
                .reversaDe(original)
                .build();

        repository.save(original);
        return mapper.toDTO(repository.save(reversa));
    }

    @Transactional
    public ComprobanteContableDTO emitir(Long id) {
        ComprobanteContable comprobante = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException("No existe comprobante con ID " + id));

        if (comprobante.getEstado() != EstadoComprobante.BORRADOR) {
            throw new ComprobanteContableException("Solo se pueden emitir comprobantes en estado BORRADOR");
        }

        if (comprobante.getTotalDebito().compareTo(comprobante.getTotalCredito()) != 0) {
            throw new ComprobanteContableException("El comprobante no está balanceado: débitos ("
                    + comprobante.getTotalDebito() + ") ≠ créditos (" + comprobante.getTotalCredito() + ")");
        }

        if (comprobante.getTotalDebito().doubleValue() == 0) {
            throw new ComprobanteContableException("El comprobante no tiene asientos o los montos son 0");
        }

        comprobante.setEstado(EstadoComprobante.EMITIDO);
        return mapper.toDTO(repository.save(comprobante));
    }

    @Transactional(readOnly = true)
    public boolean estaBalanceado(Long id) {
        ComprobanteContable comprobante = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException("No existe comprobante con ID " + id));

        return comprobante.getTotalDebito().compareTo(comprobante.getTotalCredito()) == 0;
    }

    @Transactional(readOnly = true)
    public byte[] exportarComprobantesPorNomina(Long idNomina, Pageable pageable) {
        Nomina nomina = nominaRepository.findById(idNomina)
                .orElseThrow(() -> new ComprobanteContableException("No existe nómina con ID " + idNomina));
        StringBuilder infoNomina = new StringBuilder();
        infoNomina.append("NÓMINA: ").append(nomina.getIdNomina()).append("\n");
        infoNomina.append("PERIODO: ").append(nomina.getPeriodo()).append("\n");
        infoNomina.append("ESTADO: ").append(nomina.getEstado()).append("\n");
        infoNomina.append("FECHA PROCESO: ").append(nomina.getFechaProceso()).append("\n");
        if (nomina.getGrupoPlanilla() != null) {
            var grupo = nomina.getGrupoPlanilla();
            infoNomina.append("GRUPO PLANILLA:").append("\n");
            infoNomina.append("  Nombre: ").append(grupo.getNombre()).append("\n");
            if (grupo.getDescripcion() != null)
                infoNomina.append("  Descripción: ").append(grupo.getDescripcion()).append("\n");
            if (grupo.getSucursal() != null) {
                infoNomina.append("  Sucursal: ").append(grupo.getSucursal().getNombre()).append("\n");
                infoNomina.append("  Direccion: ").append(grupo.getSucursal().getDireccion()).append("\n");
                infoNomina.append("  Ciudad: ").append(grupo.getSucursal().getCiudad()).append("\n");
                infoNomina.append("  Pais: ").append(grupo.getSucursal().getPais()).append("\n");
            }
            if (grupo.getMoneda() != null)
                infoNomina.append("  Fecha creación: ").append(grupo.getMoneda()).append("\n");
            if (grupo.getTipoCiclo() != null)
                infoNomina.append("  Fecha modificación: ").append(grupo.getTipoCiclo()).append("\n");
        }
        if (nomina.getTipoPago() != null) {
            var tipoPago = nomina.getTipoPago();
            infoNomina.append("TIPO PAGO:").append("\n");
            infoNomina.append("  Nombre: ").append(tipoPago.getNombre()).append("\n");
            if (tipoPago.getDescripcion() != null)
                infoNomina.append("  Descripción: ").append(tipoPago.getDescripcion()).append("\n");
        }
        if (nomina.getPlantillaPlanilla() != null) {
            var plantilla = nomina.getPlantillaPlanilla();
            infoNomina.append("PLANTILLA PLANILLA:").append("\n");
            infoNomina.append("  Nombre: ").append(plantilla.getNombre()).append("\n");
            if (plantilla.getDescripcion() != null)
                infoNomina.append("  Descripción: ").append(plantilla.getDescripcion()).append("\n");
        }
        if (nomina.getFlujoAprobacion() != null) {
            var flujo = nomina.getFlujoAprobacion();

            infoNomina.append("FLUJO APROBACIÓN:").append("\n");
            infoNomina.append("  Nombre: ").append(flujo.getNombre()).append("\n");
            if (flujo.getDescripcion() != null)
                infoNomina.append("  Descripción: ").append(flujo.getDescripcion()).append("\n");
        }

        Page<ComprobanteContable> comprobantes = repository.findByNomina_IdNomina(idNomina, pageable);
        if (comprobantes.isEmpty()) {
            throw new ComprobanteContableException("No existen comprobantes para la nómina " + idNomina);
        }

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Reporte de Comprobantes - Nómina " + idNomina);
                contentStream.newLineAtOffset(0, -20);
                for (String line : infoNomina.toString().split("\\n")) {
                    contentStream.showText(line);
                    contentStream.newLineAtOffset(0, -20);
                }
                contentStream.endText();

                contentStream.setFont(PDType1Font.HELVETICA, 12);
                int y = 750 - 20 * (infoNomina.toString().split("\\n").length + 2);
                for (ComprobanteContable c : comprobantes.getContent()) {
                    contentStream.beginText();
                    contentStream.newLineAtOffset(50, y);
                    contentStream.showText(
                            String.format("Comprobante %s | Fecha: %s | Débito: %.2f | Crédito: %.2f | Estado: %s",
                                    c.getNumero(),
                                    c.getFecha(),
                                    c.getTotalDebito(),
                                    c.getTotalCredito(),
                                    c.getEstado()));
                    contentStream.endText();
                    y -= 20;
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Error al generar el PDF: " + e.getMessage(), e);
        }
    }

    private void validarRequest(ComprobanteContableRequest request) {
        if (request.totalDebito().compareTo(request.totalCredito()) != 0) {
            throw new ComprobanteContableException("El comprobante no está balanceado: débitos ≠ créditos");
        }
    }
}