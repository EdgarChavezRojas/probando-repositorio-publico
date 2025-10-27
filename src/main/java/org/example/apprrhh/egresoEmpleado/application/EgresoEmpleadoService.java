package org.example.apprrhh.egresoEmpleado.application;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoRepository;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoDTO;
import org.example.apprrhh.egresoEmpleado.application.dto.EgresoEmpleadoRequest;
import org.example.apprrhh.egresoEmpleado.application.mapper.EgresoEmpleadoMapper;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleadoRepository;
import org.example.apprrhh.egresoEmpleado.domain.EstadoEgreso;
import org.example.apprrhh.egresoEmpleado.infrastructure.EgresoEmpleadoException;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EgresoEmpleadoService {

    private final EgresoEmpleadoRepository repository;
    private final EgresoEmpleadoMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final BoletaPagoRepository boletaPagoRepository;
    private final BoletaEgresoRepository boletaEgresoRepository;

    @Transactional
    public EgresoEmpleadoDTO crear(EgresoEmpleadoRequest request) {
        validarRequest(request);
        EgresoEmpleado entity = mapper.toEntity(request);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public EgresoEmpleadoDTO actualizar(Long id, EgresoEmpleadoRequest request) {
        validarRequest(request);
        EgresoEmpleado existente = repository.findById(id)
                .orElseThrow(() -> new EgresoEmpleadoException("No existe egreso con ID %d".formatted(id)));
        mapper.updateFromRequest(request, existente);
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional(readOnly = true)
    public EgresoEmpleadoDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new EgresoEmpleadoException("No existe egreso con ID %d".formatted(id)));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new EgresoEmpleadoException("No existe egreso con ID %d".formatted(id));
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<EgresoEmpleadoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<EgresoEmpleadoDTO> filtrarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado_IdEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<EgresoEmpleadoDTO> filtrarPorPeriodo(String periodo, Pageable pageable) {
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<EgresoEmpleadoDTO> filtrarPorEstado(String estado, Pageable pageable) {
        return repository.findByEstado(estado.toUpperCase(), pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<ConsolidadoEgresoDTO> obtenerConsolidadoPorPeriodo(String periodo) {
        return repository.obtenerConsolidadoPorPeriodo(periodo);
    }

    @Transactional
    public void aplicarEgresoEnBoleta(Long idEgreso, Long idBoleta) {
        EgresoEmpleado egreso = repository.findById(idEgreso)
                .orElseThrow(() -> new EgresoEmpleadoException("Egreso no encontrado"));

        if (!egreso.getEstado().equals(EstadoEgreso.APROBADO)) {
            throw new EgresoEmpleadoException("Solo los egresos aprobados pueden aplicarse a una boleta.");
        }
        BoletaPago boletaPago = boletaPagoRepository.findById(idBoleta).orElseThrow(
                () -> new EgresoEmpleadoException("Boleta de pago no encontrada")
        );
        BoletaEgreso boletaEgreso = new BoletaEgreso();
        boletaEgreso.setBoletaPago(boletaPago);
        boletaEgreso.setEgresoEmpleado(egreso);
        boletaEgreso.setMonto(egreso.getMonto());

        boletaEgresoRepository.save(boletaEgreso);
    }
    @Transactional(readOnly = true)
    public byte[] generarReportePDF(String periodo) {

        // Usar proxy para llamada transaccional
        EgresoEmpleadoService proxy = (EgresoEmpleadoService) org.springframework.aop.framework.AopContext.currentProxy();
        List<ConsolidadoEgresoDTO> datos = proxy.obtenerConsolidadoPorPeriodo(periodo);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDPageContentStream content = new PDPageContentStream(document, page);
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.newLineAtOffset(50, 750);
            content.showText("Reporte de Egresos - Periodo: %s".formatted(periodo));
            content.endText();
            float y = 700;
            content.setFont(PDType1Font.HELVETICA, 12);
            final String COLUMNAS = "Empleado | Periodo | Total Descuentos";
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText(COLUMNAS);
            content.endText();
            y -= 20;
            for (ConsolidadoEgresoDTO dto : datos) {
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText("%s | %s | %s".formatted(dto.nroDoc(), dto.periodo(), dto.totalDescuentos()));
                content.endText();
                y -= 20;
            }
            content.close();
            document.save(baos);

            return baos.toByteArray();
        } catch (Exception e) {
            throw new EgresoEmpleadoException("Error al generar el PDF: %s".formatted(e.getMessage()));
        }
    }
    private void validarRequest(EgresoEmpleadoRequest request) {
        if (request.monto() == null || request.monto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new EgresoEmpleadoException("El monto debe ser mayor a cero.");
        }

        if (repository.existsByEmpleadoAndTipoAndPeriodo(
                request.idEmpleado(),
                request.idTipoEgreso(),
                request.periodo())) {
            throw new EgresoEmpleadoException("Ya existe un egreso de este tipo en el mismo período para este empleado.");
        }

        if (request.monto().compareTo(BigDecimal.valueOf(empleadoRepository.findById(request.idEmpleado()).orElseThrow(
                () -> new EgresoEmpleadoException("No existe empleado con ID %d".formatted(request.idEmpleado()))
        ).getPuesto().getSalarioBase())) > 0) {
            throw new EgresoEmpleadoException("El egreso no puede superar el salario del empleado.");
        }
    }
}