package org.example.apprrhh.pagoPersonal.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.notificacion.application.event.PagoPersonalEstadoEvent;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoView;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalRequest;
import org.example.apprrhh.pagoPersonal.application.mapper.PagoPersonalMapper;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonalRepository;
import org.example.apprrhh.pagoPersonal.infrastructure.PagoPersonalException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoPersonalService {
    private final PagoPersonalRepository repository;
    private final PagoPersonalMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Transactional(readOnly = true)
    public Page<PagoPersonal> buscarPorRangoFechaEntidad(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return repository.findByFechaPagoBetween(desde, hasta, pageable);
    }
    @Transactional
    public PagoPersonalDTO crear(PagoPersonalRequest request) {
        String referenciaSanitizada = request.referencia() != null ? org.apache.commons.text.StringEscapeUtils.escapeHtml4(request.referencia()) : null;
        PagoPersonalRequest requestSanitizado = new PagoPersonalRequest(
            request.idEmpleado(),
            request.idNomina(),
            request.metodoPago(),
            request.monto(),
            request.fechaPago(),
            referenciaSanitizada,
            request.estado()
        );
        validarRequest(requestSanitizado);
        var pago = mapper.toEntity(requestSanitizado);
        pago.setFechaPago(LocalDateTime.now());
        repository.save(pago);


        publisher.publishEvent(new PagoPersonalEstadoEvent(
                pago.getEmpleado().getIdEmpleado(),
                pago.getIdPago(),
                pago.getEstado()
        ));

        return mapper.toDTO(pago);
    }

    @Transactional(readOnly = true)
    public Page<PagoPersonalDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PagoPersonalDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PagoPersonalDTO> listarPorEstado(String estado, Pageable pageable) {
        EstadoPago estadoEnum;
        try {
            estadoEnum = ValidationUtils.validarEnum(EstadoPago.class, estado, "estado");
        } catch (IllegalArgumentException e) {
            throw new PagoPersonalException(e.getMessage());
        }
        return repository.findByEstado(estadoEnum, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PagoPersonalDTO> listarPorRangoFecha(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return repository.findByFechaPagoBetween(desde, hasta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<ConsolidadoPagoEmpleadoView> consolidarPorEmpleado(LocalDateTime desde, LocalDateTime hasta) {
        if (desde != null && hasta != null) {
            return repository.consolidadoPorEmpleado(desde, hasta);
        } else if (desde != null) {
            return repository.consolidadoPorEmpleadoDesde(desde);
        } else if (hasta != null) {
            return repository.consolidadoPorEmpleadoHasta(hasta);
        } else {
            return repository.consolidadoPorEmpleadoTodos();
        }
    }

    @Transactional(readOnly = true)
    public List<ConsolidadoPagoNominaDTO> consolidarPorNomina(LocalDateTime desde, LocalDateTime hasta) {
        if (desde != null && hasta != null) {
            return repository.consolidadoPorNominaEntreFechas(desde, hasta);
        } else if (desde != null) {
            return repository.consolidadoPorNominaDesde(desde);
        } else if (hasta != null) {
            return repository.consolidadoPorNominaHasta(hasta);
        } else {
            return repository.consolidadoPorNominaTodos();
        }
    }

    @Transactional
    public PagoPersonalDTO actualizar(Long id, PagoPersonalRequest request) {
        validarRequest(request);
        PagoPersonal existente = repository.findById(id)
                .orElseThrow(() -> new PagoPersonalException("Pago no encontrado con id %d".formatted(id)));

        var prevEstado = existente.getEstado();
        mapper.updateFromRequest(request, existente);
        existente = repository.save(existente);

        if (prevEstado != existente.getEstado()) {
            publisher.publishEvent(new PagoPersonalEstadoEvent(
                    existente.getEmpleado().getIdEmpleado(),
                    existente.getIdPago(),
                    existente.getEstado()
            ));
        }
        return mapper.toDTO(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new PagoPersonalException("No existe el pago con ID %d".formatted(id));
        }
        repository.deleteById(id);
    }
    private void validarRequest(PagoPersonalRequest request) {
        try {
            ValidationUtils.validarMontoPositivo(request.monto(), "monto");
            ValidationUtils.validarFechaNoFutura(request.fechaPago(), "fechaPago");
        } catch (IllegalArgumentException e) {
            throw new PagoPersonalException(e.getMessage());
        }
    }
}
