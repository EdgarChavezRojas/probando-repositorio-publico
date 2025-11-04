package org.example.apprrhh.historialAntiguedadEmp.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.HistorialAntiguedadEmpRequest;
import org.example.apprrhh.historialAntiguedadEmp.application.dto.ResumenAntiguedadDTO;
import org.example.apprrhh.historialAntiguedadEmp.application.mapper.HistorialAntiguedadEmpMapper;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmp;
import org.example.apprrhh.historialAntiguedadEmp.domain.HistorialAntiguedadEmpRepository;
import org.example.apprrhh.historialAntiguedadEmp.infrastructure.HistorialAntiguedadEmpException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

@Service
@RequiredArgsConstructor
public class HistorialAntiguedadEmpService {

    private final HistorialAntiguedadEmpRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final HistorialAntiguedadEmpMapper mapper;


    @Transactional
    public HistorialAntiguedadEmpDTO crear(HistorialAntiguedadEmpRequest request) {
        HistorialAntiguedadEmpRequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest);
        HistorialAntiguedadEmp entity = mapper.toEntity(safeRequest);
        entity.setEmpleado(empleadoRepository.findById(safeRequest.idEmpleado())
                .orElseThrow(() -> new HistorialAntiguedadEmpException("Empleado no encontrado")));
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<HistorialAntiguedadEmpDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<HistorialAntiguedadEmpDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleadoId(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<HistorialAntiguedadEmpDTO> listarPorPeriodo(String periodo, Pageable pageable) {
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }

    @Transactional
    public HistorialAntiguedadEmpDTO actualizar(Long id, HistorialAntiguedadEmpRequest request) {
        HistorialAntiguedadEmpRequest safeRequest = sanitizeRequest(request);
        validarRequest(safeRequest);
        HistorialAntiguedadEmp existente = repository.findById(id)
                .orElseThrow(() -> new HistorialAntiguedadEmpException("Historial no encontrado"));
        mapper.updateFromRequest(safeRequest, existente);
        existente.setEmpleado(empleadoRepository.findById(safeRequest.idEmpleado())
                .orElseThrow(() -> new HistorialAntiguedadEmpException("Empleado no encontrado")));
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id))
            throw new HistorialAntiguedadEmpException("No existe historial con ID %d".formatted(id));
        repository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public byte[] generarReportePorEmpleado(Long idEmpleado) {
        List<HistorialAntiguedadEmp> historial = repository.findByEmpleadoId(idEmpleado, Pageable.unpaged()).getContent();
        if (historial.isEmpty()) {
            throw new HistorialAntiguedadEmpException("No hay historial para el empleado con ID %d".formatted(idEmpleado));
        }
        return generarPdfHistorialAntiguedad(idEmpleado, historial);
    }

    // Método extraído para facilitar el test y el mockeo
    private byte[] generarPdfHistorialAntiguedad(Long idEmpleado, List<HistorialAntiguedadEmp> historial) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream content = new PDPageContentStream(doc, page);
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.beginText();
            content.setLeading(14.5f);
            content.newLineAtOffset(50, 750);
            content.showText("Reporte de Antigüedad - Empleado %d".formatted(idEmpleado));
            content.newLine();

            content.setFont(PDType1Font.HELVETICA, 12);
            for (HistorialAntiguedadEmp h : historial) {
                content.showText("Periodo: %s | Años: %d | %%: %s".formatted(h.getPeriodo(), h.getAniosCalc(), h.getPorcentajeAplicado()));
                content.newLine();
            }

            content.endText();
            content.close();

            doc.save(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new HistorialAntiguedadEmpException("Error al generar PDF: %s".formatted(e.getMessage()));
        }
    }
    @Transactional
    public ResumenAntiguedadDTO obtenerResumenEmpleado(Long idEmpleado) {
        ResumenAntiguedadDTO resumen = repository.obtenerResumenPorEmpleado(idEmpleado)
                .orElseThrow(() -> new HistorialAntiguedadEmpException("No existe historial para el empleado %d".formatted(idEmpleado)));

        List<BigDecimal> porcentajes = repository.findUltimoPorcentajeByEmpleado(idEmpleado);
        BigDecimal ultimoPorcentaje = porcentajes.isEmpty() ? BigDecimal.ZERO : porcentajes.getFirst();

        return new ResumenAntiguedadDTO(
            resumen.idEmpleado(),
            resumen.totalPeriodos(),
            resumen.maxAniosCalculados(),
            resumen.promedioPorcentaje(),
            ultimoPorcentaje
        );
    }

    private void validarRequest(HistorialAntiguedadEmpRequest request) {
        if (request.aniosCalc() < 0) {
            throw new HistorialAntiguedadEmpException("Los años calculados no pueden ser negativos");
        }
        if (request.porcentajeAplicado().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new HistorialAntiguedadEmpException("El porcentaje aplicado no puede ser negativo");
        }
        if (repository.existsByEmpleadoIdAndPeriodo(request.idEmpleado(), request.periodo())) {
            throw new HistorialAntiguedadEmpException(
                    "Ya existe un registro para el empleado %d en el período %s".formatted(request.idEmpleado(), request.periodo())
            );
        }
    }
    private HistorialAntiguedadEmpRequest sanitizeRequest(HistorialAntiguedadEmpRequest request) {
        String safePeriodo = org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(request.periodo());
        return new HistorialAntiguedadEmpRequest(
                request.idEmpleado(),
                request.aniosCalc(),
                request.porcentajeAplicado(),
                safePeriodo
        );
    }

}