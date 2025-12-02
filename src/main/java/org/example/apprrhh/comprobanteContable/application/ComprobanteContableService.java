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
    private static final String MSG_NO_EXISTE_COMPROBANTE = "No existe comprobante con ID ";
    private static final String NOMBRE_FORMAT = "  Nombre: %s%n";
    private static final String DESCRIPCION_FORMAT = "  Descripción: %s%n";

    @Transactional
    public ComprobanteContableDTO crear(ComprobanteContableRequest request) {
        validarRequest(request);
        Nomina nomina = nominaRepository.findById(request.idNomina())
                .orElseThrow(() -> new ComprobanteContableException(String.format("No existe nómina con ID %d", request.idNomina())));
        ComprobanteContable entity = mapper.toEntity(request);
        entity.setNomina(nomina);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public ComprobanteContableDTO actualizar(Long id, ComprobanteContableRequest request) {
        validarRequest(request);
        ComprobanteContable existente = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException(MSG_NO_EXISTE_COMPROBANTE + id));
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
        return repository.findByIdNomina(idNomina, pageable).map(mapper::toDTO);
    }

    @Transactional
    public ComprobanteContableDTO revertir(Long id) {
        ComprobanteContable original = repository.findById(id)
                .orElseThrow(() -> new ComprobanteContableException(MSG_NO_EXISTE_COMPROBANTE + id));

        if (original.getEstado() == EstadoComprobante.ANULADO) {
            throw new ComprobanteContableException("El comprobante ya está anulado");
        }

        original.setEstado(EstadoComprobante.ANULADO);

        ComprobanteContable reversa = ComprobanteContable.builder()
                .nomina(original.getNomina())
                .numero(String.format("%s-REV", original.getNumero()))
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
                .orElseThrow(() -> new ComprobanteContableException(MSG_NO_EXISTE_COMPROBANTE + id));

        return comprobante.getTotalDebito().compareTo(comprobante.getTotalCredito()) == 0;
    }

    @Transactional(readOnly = true)
    public byte[] exportarComprobantesPorNomina(Long idNomina, Pageable pageable) {
        Nomina nomina = nominaRepository.findById(idNomina)
                .orElseThrow(() -> new ComprobanteContableException(String.format("No existe nómina con ID %d", idNomina)));
        String infoNomina = buildInfoNomina(nomina);
        Page<ComprobanteContable> comprobantes = repository.findByIdNomina(idNomina, pageable);
        if (comprobantes.isEmpty()) {
            throw new ComprobanteContableException(String.format("No existen comprobantes para la nómina %d", idNomina));
        }
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                writeComprobantesToPDF(comprobantes, infoNomina, contentStream);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new ComprobanteContableException(String.format("Error al generar el PDF: %s", e.getMessage()));
        }
    }


    private void validarRequest(ComprobanteContableRequest request) {
        if (request.totalDebito().compareTo(request.totalCredito()) != 0) {
            throw new ComprobanteContableException("El comprobante no está balanceado: débitos ≠ créditos");
        }
    }

    private String buildInfoNomina(Nomina nomina) {
        return String.format("NÓMINA: %d%nPERIODO: %s%nESTADO: %s%nFECHA PROCESO: %s%n%s%s%s%s",
                nomina.getIdNomina(),
                nomina.getPeriodo(),
                nomina.getEstado(),
                nomina.getFechaProceso(),
                buildGrupoPlanilla(nomina),
                buildTipoPago(nomina),
                buildPlantillaPlanilla(nomina),
                buildFlujoAprobacion(nomina));
    }

    private String buildGrupoPlanilla(Nomina nomina) {
        if (nomina.getGrupoPlanilla() == null) return "";
        var grupo = nomina.getGrupoPlanilla();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("GRUPO PLANILLA:%n"));
        sb.append(String.format(NOMBRE_FORMAT, grupo.getNombre()));
        if (grupo.getDescripcion() != null) sb.append(String.format(DESCRIPCION_FORMAT, grupo.getDescripcion()));
        if (grupo.getSucursal() != null) {
            sb.append(String.format("  Sucursal: %s%n", grupo.getSucursal().getNombre()));
            sb.append(String.format("  Direccion: %s%n", grupo.getSucursal().getDireccion()));
            sb.append(String.format("  Ciudad: %s%n", grupo.getSucursal().getCiudad()));
            sb.append(String.format("  Pais: %s%n", grupo.getSucursal().getPais()));
        }
        if (grupo.getMoneda() != null) sb.append(String.format("  Fecha creación: %s%n", grupo.getMoneda()));
        if (grupo.getTipoCiclo() != null) sb.append(String.format("  Fecha modificación: %s%n", grupo.getTipoCiclo()));
        return sb.toString();
    }

    private String buildTipoPago(Nomina nomina) {
        if (nomina.getTipoPago() == null) return "";
        var tipoPago = nomina.getTipoPago();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("TIPO PAGO:%n"));
        sb.append(String.format(NOMBRE_FORMAT, tipoPago.getNombre()));
        if (tipoPago.getDescripcion() != null) sb.append(String.format(DESCRIPCION_FORMAT, tipoPago.getDescripcion()));
        return sb.toString();
    }

    private String buildPlantillaPlanilla(Nomina nomina) {
        if (nomina.getPlantillaPlanilla() == null) return "";
        var plantilla = nomina.getPlantillaPlanilla();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("PLANTILLA PLANILLA:%n"));
        sb.append(String.format(NOMBRE_FORMAT, plantilla.getNombre()));
        if (plantilla.getDescripcion() != null) sb.append(String.format(DESCRIPCION_FORMAT, plantilla.getDescripcion()));
        return sb.toString();
    }

    private String buildFlujoAprobacion(Nomina nomina) {
        if (nomina.getFlujoAprobacion() == null) return "";
        var flujo = nomina.getFlujoAprobacion();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("FLUJO APROBACIÓN:%n"));
        sb.append(String.format(NOMBRE_FORMAT, flujo.getNombre()));
        if (flujo.getDescripcion() != null) sb.append(String.format(DESCRIPCION_FORMAT, flujo.getDescripcion()));
        return sb.toString();
    }

    private void writeComprobantesToPDF(Page<ComprobanteContable> comprobantes, String infoNomina, PDPageContentStream contentStream) throws IOException {
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
        contentStream.beginText();
        contentStream.newLineAtOffset(50, 750);
        contentStream.showText("Reporte de Comprobantes - Nómina");
        contentStream.newLineAtOffset(0, -20);
        for (String line : infoNomina.split("\\r?\\n")) {
            String sanitized = line.replaceAll("\\p{Cntrl}", "");
            contentStream.showText(sanitized);
            contentStream.newLineAtOffset(0, -20);
        }
        contentStream.endText();
        contentStream.setFont(PDType1Font.HELVETICA, 12);
        int y = 750 - 20 * (infoNomina.split("\\r?\\n").length + 2);
        for (ComprobanteContable c : comprobantes.getContent()) {
            contentStream.beginText();
            contentStream.newLineAtOffset(50, y);
            String text = String.format("Comprobante %s | Fecha: %s | Débito: %.2f | Crédito: %.2f | Estado: %s",
                    c.getNumero(),
                    c.getFecha(),
                    c.getTotalDebito(),
                    c.getTotalCredito(),
                    c.getEstado());
            text = text.replaceAll("\\p{Cntrl}", "");
            contentStream.showText(text);
            contentStream.endText();
            y -= 20;
        }
    }


}
