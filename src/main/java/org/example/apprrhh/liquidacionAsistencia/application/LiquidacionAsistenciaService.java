package org.example.apprrhh.liquidacionAsistencia.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaDTO;
import org.example.apprrhh.liquidacionAsistencia.application.dto.LiquidacionAsistenciaRequest;
import org.example.apprrhh.liquidacionAsistencia.application.mapper.LiquidacionAsistenciaMapper;
import org.example.apprrhh.liquidacionAsistencia.domain.EstadoLiquidacion;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistenciaRepository;
import org.example.apprrhh.liquidacionAsistencia.infrastructure.LiquidacionAsistenciaException;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.shared.config.PaginationProperties;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalleRepository;
import org.example.apprrhh.notificacion.application.event.LiquidacionEstadoEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class LiquidacionAsistenciaService {

    private final LiquidacionAsistenciaRepository repository;
    private final LiquidacionAsistenciaMapper mapper;
    private final ApplicationEventPublisher publisher;
    private final LiquidacionAsistenciaDetalleRepository detalleRepo;
    private final PaginationProperties paginationProperties;

    @Transactional
    public LiquidacionAsistenciaDTO crear(LiquidacionAsistenciaRequest request) {
        validarRequest(request, null);
        LiquidacionAsistencia entity = mapper.toEntity(request);
        entity.setEstado(validarEstado(request.estado()));
        entity = repository.save(entity);
        // Notificar a cada empleado afectado (paginado)
        notificarDetallesPaginado(entity);
        return mapper.toDTO(entity);
    }

    // 🔹 Obtener todos
    @Transactional(readOnly = true)
    public Page<LiquidacionAsistenciaDTO> obtenerTodos(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    // 🔹 Obtener por ID
    @Transactional(readOnly = true)
    public LiquidacionAsistenciaDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new LiquidacionAsistenciaException("No se encontró liquidación con ID " + id));
    }

    // 🔹 Actualizar
    @Transactional
    public LiquidacionAsistenciaDTO actualizar(Long id, LiquidacionAsistenciaRequest request) {
        validarRequest(request, id);

        LiquidacionAsistencia existente = repository.findById(id)
                .orElseThrow(() -> new LiquidacionAsistenciaException("No existe liquidación con ID " + id));

        var prevEstado = existente.getEstado();
        mapper.updateFromRequest(request, existente);
        existente.setEstado(validarEstado(request.estado()));
        existente = repository.save(existente);
        if (prevEstado != existente.getEstado()) {
            // Notificar a cada empleado afectado (paginado)
            notificarDetallesPaginado(existente);
        }
        return mapper.toDTO(existente);
    }

    // 🔹 Eliminar
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new LiquidacionAsistenciaException("No existe liquidación con ID " + id);
        }
        repository.deleteById(id);
    }

    // 🔹 Buscar por fecha
    @Transactional(readOnly = true)
    public Page<LiquidacionAsistenciaDTO> buscarPorFecha(LocalDate fecha, Pageable pageable) {
        return repository.findByFechaProceso(fecha, pageable).map(mapper::toDTO);
    }


    private void validarRequest(LiquidacionAsistenciaRequest request, Long id) {
        try {
            validarEstado(request.estado());
        } catch (IllegalArgumentException e) {
            throw new LiquidacionAsistenciaException(e.getMessage());
        }

        if (request.fechaProceso().isAfter(LocalDate.now())) {
            throw new LiquidacionAsistenciaException("La fecha de proceso no puede ser futura.");
        }

        boolean existe = repository.existsByNomina_IdNominaAndPeriodo(request.idNomina(), request.periodo());
        if (existe && (id == null || !repository.findById(id)
                .map(l -> l.getNomina().getIdNomina().equals(request.idNomina()) && l.getPeriodo().equals(request.periodo()))
                .orElse(false))) {
            throw new LiquidacionAsistenciaException("Ya existe una liquidación para esta nómina y período.");
        }
    }

    private EstadoLiquidacion validarEstado(String estado) {
        try {
            return ValidationUtils.validarEnum(EstadoLiquidacion.class, estado, "estado");
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
    }
    private void notificarDetallesPaginado(LiquidacionAsistencia liq) {
        int page = 0;
        Page<LiquidacionAsistenciaDetalle> detallesPage;
        do {
            detallesPage = detalleRepo.findByLiquidacion_IdLiquidacionAsistencia(
                    liq.getIdLiquidacionAsistencia(), PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            detallesPage.forEach(d -> publisher.publishEvent(new LiquidacionEstadoEvent(
                    d.getEmpleado().getIdEmpleado(),
                    liq.getIdLiquidacionAsistencia(),
                    liq.getEstado(),
                    liq.getPeriodo()
            )));
            page++;
        } while (detallesPage.hasNext());
    }
}