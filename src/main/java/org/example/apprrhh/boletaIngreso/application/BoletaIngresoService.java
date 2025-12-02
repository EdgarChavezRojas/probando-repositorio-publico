package org.example.apprrhh.boletaIngreso.application;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoDTO;
import org.example.apprrhh.boletaIngreso.application.dto.BoletaIngresoRequest;
import org.example.apprrhh.boletaIngreso.application.mapper.BoletaIngresoMapper;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngreso;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoId;
import org.example.apprrhh.boletaIngreso.domain.BoletaIngresoRepository;
import org.example.apprrhh.boletaIngreso.infrastructure.BoletaIngresoException;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BoletaIngresoService {

    private final BoletaIngresoRepository repository;
    private final BoletaIngresoMapper mapper;
    private final BoletaPagoRepository boletaPagoRepository;
    private final IngresoEmpleadoRepository ingresoEmpleadoRepository;

    private static final String NO_EXISTE_REGISTRO = "No existe registro con boleta %s e ingreso %s";

    @Transactional
    public BoletaIngresoDTO create(BoletaIngresoRequest request) {
        validarRequest(request);

        BoletaIngresoId id = new BoletaIngresoId(request.idBoleta(), request.idIngreso());

        if (repository.existsById(id)) {
            throw new BoletaIngresoException("Ya existe una relación entre la boleta %s y el ingreso %s".formatted(request.idBoleta(), request.idIngreso()));
        }

        BoletaIngreso entity = mapper.toEntity(request);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public BoletaIngresoDTO update(Long idBoleta, Long idIngreso, BoletaIngresoRequest request) {
        validarRequest(request);

        BoletaIngresoId id = new BoletaIngresoId(idBoleta, idIngreso);
        BoletaIngreso existente = repository.findById(id)
                .orElseThrow(() -> new BoletaIngresoException(String.format(NO_EXISTE_REGISTRO, idBoleta, idIngreso)));

        // Actualizamos solo monto (las FKs son parte del ID)
        existente.setMonto(request.monto());

        return mapper.toDTO(repository.save(existente));
    }
    @Transactional
    public BoletaIngresoDTO update(BoletaIngresoId id, BoletaIngresoRequest request) {
        validarRequest(request);
        BoletaIngreso boleta = repository.findById(id)
            .orElseThrow(() -> new BoletaIngresoException("Boleta ingreso no encontrada"));
        // Validar que los IDs del request coincidan con los del path
        if (!id.getBoletaId().equals(request.idBoleta()) || !id.getIngresoId().equals(request.idIngreso())) {
            throw new BoletaIngresoException("Los IDs del request no coinciden con los del path");
        }
        boleta.setMonto(request.monto());
        // Si hay otros campos editables, agregarlos aquí
        return mapper.toDTO(repository.save(boleta));
    }

    @Transactional
    public void delete(BoletaIngresoId id) {

        if (!repository.existsById(id)) {
            throw new BoletaIngresoException(String.format(NO_EXISTE_REGISTRO, id.getBoletaId(), id.getIngresoId()));
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BoletaIngresoDTO getById(BoletaIngresoId id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new BoletaIngresoException(String.format(NO_EXISTE_REGISTRO, id.getBoletaId(), id.getIngresoId())));
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> getByBoleta(Long idBoleta, Pageable pageable) {
        return repository.findByBoleta(idBoleta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> getByIngreso(Long idIngreso, Pageable pageable) {
        return repository.findByIngreso(idIngreso, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public byte[] exportarBoletaIngresosPdf(Long idBoleta) {
        List<BoletaIngreso> ingresos = repository.findAll().stream()
                .filter(bi -> bi.getBoletaPago().getIdBoletaPago().equals(idBoleta))
                .toList();
        if (ingresos.isEmpty()) {
            throw new BoletaIngresoException("No existen ingresos para la boleta con ID %s".formatted(idBoleta));
        }
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                int margin = 50;
                int yStart = 750;
                Empleado empleado = ingresos.getFirst().getBoletaPago().getEmpleado();
                yStart = dibujarEncabezado(contentStream, margin, yStart, idBoleta);
                yStart = dibujarInfoEmpleado(contentStream, margin, yStart, empleado);
                dibujarTablaIngresos(contentStream, margin, yStart - 50, ingresos);
            }
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BoletaIngresoException("Error al generar PDF: %s".formatted(e.getMessage()));
        }
    }



    @Transactional(readOnly = true)
    public BigDecimal obtenerConsolidadoPorBoleta(Long idBoleta) {
        if (idBoleta == null || idBoleta <= 0) throw new BoletaIngresoException("ID de boleta inválido");
        return repository.obtenerConsolidadoPorBoleta(idBoleta);
    }

    @Transactional(readOnly = true)
    public BigDecimal obtenerConsolidadoPorIngreso(Long idIngreso) {
        if (idIngreso == null || idIngreso <= 0) throw new BoletaIngresoException("ID de ingreso inválido");
        return repository.obtenerConsolidadoPorIngreso(idIngreso);
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> buscarPorMonto(BigDecimal min, BigDecimal max, Pageable pageable) {
        if (min == null || max == null || min.compareTo(max) > 0) {
            throw new BoletaIngresoException("Rango de montos inválido");
        }
        return repository.findByMontoBetween(min, max, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> buscarPorPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new BoletaIngresoException("Rango de fechas inválido");
        }
        return repository.findByPeriodo(desde, hasta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<BoletaIngresoDTO> buscarPorSucursal(Long idSucursal, Pageable pageable) {
        if (idSucursal == null || idSucursal <= 0) throw new BoletaIngresoException("ID de sucursal inválido");
        return repository.findBySucursal(idSucursal, pageable).map(mapper::toDTO);
    }


    private void validarRequest(BoletaIngresoRequest request) {
        if (request.monto() == null) {
            throw new BoletaIngresoException("El monto debe ser mayor a cero.");
        }
        if (!boletaPagoRepository.existsById(request.idBoleta())) {
            throw new BoletaIngresoException("No existe la boleta con ID %s".formatted(request.idBoleta()));
        }
        if (!ingresoEmpleadoRepository.existsById(request.idIngreso())) {
            throw new BoletaIngresoException("No existe el ingreso con ID %s".formatted(request.idIngreso()));
        }
    }
    private void drawCell(PDPageContentStream contentStream, int x, int y,
                          int width, int height, String text) throws IOException {
        // Dibujar rectángulo de celda
        contentStream.addRect(x, y, width, height);
        contentStream.stroke();

        // Texto dentro de la celda
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset((float) x + 5, (float) y + 5); // pequeño margen
        contentStream.showText(text != null ? text : "");
        contentStream.endText();
    }
    private int dibujarEncabezado(PDPageContentStream contentStream, int margin, int y, Long idBoleta) throws IOException {
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
        contentStream.beginText();
        contentStream.newLineAtOffset(margin, y);
        contentStream.showText(String.format("Reporte de Ingresos - Boleta #%s", idBoleta));
        contentStream.endText();
        return y - 30;
    }

    private int dibujarInfoEmpleado(PDPageContentStream contentStream, int margin, int y, Empleado empleado) throws IOException {
        contentStream.setFont(PDType1Font.HELVETICA, 12);
        contentStream.beginText();
        contentStream.newLineAtOffset(margin, y);
        contentStream.showText(String.format("Empleado: %s | DNI: %s", empleado.getPuesto(), empleado.getNroDoc()));
        contentStream.endText();
        return y - 20;
    }

    private void dibujarTablaIngresos(PDPageContentStream contentStream, int margin, int yStart, List<BoletaIngreso> ingresos) throws IOException {
        int rowHeight = 20;
        int colWidth1 = 350;
        int colWidth2 = 100;
        int yPosition = yStart;
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        drawCell(contentStream, margin, yPosition, colWidth1, rowHeight, "Ingreso");
        drawCell(contentStream, margin + colWidth1, yPosition, colWidth2, rowHeight, "Monto");
        contentStream.setFont(PDType1Font.HELVETICA, 12);
        yPosition -= rowHeight;
        BigDecimal total = BigDecimal.ZERO;
        for (BoletaIngreso ingreso : ingresos) {
            drawCell(contentStream, margin, yPosition, colWidth1, rowHeight,
                    String.format("%s", ingreso.getIngresoEmpleado().getTipoIngreso().getDescripcion()));
            drawCell(contentStream, margin + colWidth1, yPosition, colWidth2, rowHeight,
                    String.format("%s", ingreso.getMonto()));
            total = total.add(ingreso.getMonto());
            yPosition -= rowHeight;
        }
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        drawCell(contentStream, margin, yPosition, colWidth1, rowHeight, "TOTAL");
        drawCell(contentStream, margin + colWidth1, yPosition, colWidth2, rowHeight, String.format("%s", total));
    }
}

