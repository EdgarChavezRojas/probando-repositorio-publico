package org.example.apprrhh.anticipoSueldo.application;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.commons.text.StringEscapeUtils;
import org.example.apprrhh.anticipoSueldo.application.dto.*;
import org.example.apprrhh.anticipoSueldo.application.mapper.AnticipoSueldoMapper;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldo;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldoRepository;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.example.apprrhh.anticipoSueldo.infrastructure.AnticipoSueldoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.AnticipoEstadoEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor

public class AnticipoSueldoService {

    private final AnticipoSueldoRepository repository;
    private final AnticipoSueldoMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public AnticipoSueldoDTO crear(AnticipoSueldoRequest request) {
        validarRequest(request);

        Empleado empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new AnticipoSueldoException("El empleado no existe"));


        validarLimitePorEmpleado(empleado.getIdEmpleado(), request.monto());


        if (repository.existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(
                empleado.getIdEmpleado(),
                List.of(EstadoAnticipo.PENDIENTE, EstadoAnticipo.APROBADO))) {
            throw new AnticipoSueldoException("El empleado ya tiene anticipos pendientes/aprobados");
        }


        BigDecimal salarioMensual = BigDecimal.valueOf(empleado.getPuesto().getSalarioBase());
        if (request.monto().compareTo(salarioMensual.multiply(BigDecimal.valueOf(0.5))) > 0) {
            throw new AnticipoSueldoException("El anticipo no puede superar el 50% del salario mensual");
        }

        // Sanear el campo observacion para evitar XSS
        String observacionSanitizada = request.observacion() != null ? StringEscapeUtils.escapeHtml4(request.observacion()) : null;
        AnticipoSueldoRequest requestSanitizado = new AnticipoSueldoRequest(
            request.idEmpleado(),
            request.monto(),
            observacionSanitizada
        );

        AnticipoSueldo entity = mapper.toEntity(requestSanitizado);
        entity.setEstadoAprobacion(EstadoAnticipo.PENDIENTE);
        entity.setFechaSolicitud(LocalDate.now());

        entity = repository.save(entity);
        // Notificar estado inicial
        publisher.publishEvent(new AnticipoEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdAnticipo(),
                entity.getEstadoAprobacion()
        ));
        return mapper.toDTO(entity);
    }
    @Transactional
    public AnticipoSueldoDTO actualizarEstado(Long id, EstadoAnticipo nuevoEstado) {
        AnticipoSueldo existente = repository.findById(id)
                .orElseThrow(() -> new AnticipoSueldoException("Anticipo no encontrado"));

        existente.setEstadoAprobacion(nuevoEstado);
        if (nuevoEstado == EstadoAnticipo.PAGADO) {
            existente.setFechaPago(LocalDate.now());
        }

        existente = repository.save(existente);
        // Publicar evento de cambio de estado
        publisher.publishEvent(new AnticipoEstadoEvent(
                existente.getEmpleado().getIdEmpleado(),
                existente.getIdAnticipo(),
                existente.getEstadoAprobacion()
        ));
        return mapper.toDTO(existente);
    }

    @Transactional
    public AnticipoSueldoDTO actualizar(Long id, AnticipoSueldoRequest request) {
        validarRequest(request);

        AnticipoSueldo existente = repository.findById(id)
                .orElseThrow(() -> new AnticipoSueldoException("No existe anticipo con ID " + id));


        if (existente.getEstadoAprobacion() == EstadoAnticipo.PAGADO ||
                existente.getEstadoAprobacion() == EstadoAnticipo.RECHAZADO) {
            throw new AnticipoSueldoException("No se puede actualizar un anticipo ya " +
                    existente.getEstadoAprobacion().name().toLowerCase());
        }


        Empleado empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new AnticipoSueldoException("El empleado no existe"));


        if (request.monto() != null && !request.monto().equals(existente.getMonto())) {
            validarLimitePorEmpleado(empleado.getIdEmpleado(), request.monto());

            BigDecimal salarioMensual = BigDecimal.valueOf(empleado.getPuesto().getSalarioBase());
            if (request.monto().compareTo(salarioMensual.multiply(BigDecimal.valueOf(0.5))) > 0) {
                throw new AnticipoSueldoException("El anticipo no puede superar el 50% del salario mensual");
            }

            existente.setMonto(request.monto());
        }

        existente.setObservacion(request.observacion());
        existente.setFechaSolicitud(LocalDate.now());

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional(readOnly = true)
    public Page<AnticipoSueldoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<AnticipoSueldoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<AnticipoSueldoDTO> listarPorEstado(EstadoAnticipo estado, Pageable pageable) {
        return repository.findByEstado(estado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<AnticipoSueldoDTO> listarPorRangoFechas(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByRangoFechas(desde, hasta, pageable).map(mapper::toDTO);
    }
    @Transactional
    public File generarReportePDF() throws IOException {
        List<AnticipoSueldoReporteDTO> consolidadoPorEstado = repository.obtenerConsolidadoPorEstado();
        List<AnticipoSueldoReporteMensualView> consolidadoMensual = repository.obtenerConsolidadoMensual();

        File file = new File("reporte-anticipos.pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(PDType1Font.HELVETICA_BOLD, 16);
                content.beginText();
                content.newLineAtOffset(50, 750);
                content.showText("Reporte de Anticipos de Sueldo");
                content.endText();

                int y = 720;
                content.setFont(PDType1Font.HELVETICA, 12);

                // Sección 1: Consolidado por estado
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText("Consolidado por Estado:");
                y = getY(consolidadoPorEstado, content, y);

                // Sección 2: Consolidado mensual
                y -= 20;
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText("Consolidado Mensual:");
                getYMensual(consolidadoMensual, content, y);
            }

            document.save(file);
        }
        return file;
    }

    private int getY(List<AnticipoSueldoReporteDTO> consolidadoPorEstado, PDPageContentStream content, int y) throws IOException {
        content.endText();

        y -= 20;
        for (AnticipoSueldoReporteDTO dto : consolidadoPorEstado) {
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText(dto.estado() + " | Cantidad: " + dto.cantidad() +
                    " | Total: " + dto.totalMonto() +
                    " | Promedio: " + dto.promedioMonto());
            content.endText();
            y -= 20;
        }
        return y;
    }

    private int getYMensual(List<AnticipoSueldoReporteMensualView> consolidadoMensual, PDPageContentStream content, int y) throws IOException {
        content.endText();
        y -= 20;
        for (AnticipoSueldoReporteMensualView dto : consolidadoMensual) {
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText("Mes: " + dto.getMes() +
                    " | Cantidad: " + dto.getCantidad() +
                    " | Total: " + dto.getTotalMonto() +
                    " | Promedio: " + dto.getPromedioMonto());
            content.endText();
            y -= 20;
        }
        return y;
    }

    private void validarRequest(AnticipoSueldoRequest request) {
        if (request == null) throw new AnticipoSueldoException("El request no puede ser nulo");

        if (request.monto() == null || request.monto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AnticipoSueldoException("El monto debe ser mayor a 0");
        }

        if (request.idEmpleado() == null) {
            throw new AnticipoSueldoException("Debe especificar un empleado");
        }

        if (request.observacion() != null && request.observacion().length() > 500) {
            throw new AnticipoSueldoException("La observación no puede superar los 500 caracteres");
        }
    }

    private void validarLimitePorEmpleado(Long idEmpleado, BigDecimal monto) {

        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        LocalDate finMes = inicioMes.plusMonths(1).minusDays(1);

        Long conteo = repository.countByEmpleado_IdEmpleadoAndFechaSolicitudBetween(
                idEmpleado, inicioMes, finMes);

        if (conteo >= 2) {
            throw new AnticipoSueldoException("El empleado ya tiene 2 anticipos este mes");
        }


        BigDecimal acumulado = repository.sumMontoByEmpleadoAndPeriodo(
                idEmpleado, inicioMes, finMes).orElse(BigDecimal.ZERO);

        if (acumulado.add(monto).compareTo(BigDecimal.valueOf(2000)) > 0) {
            throw new AnticipoSueldoException("El empleado ya alcanzó el tope de anticipos este mes (2000 Bs)");
        }
    }
}