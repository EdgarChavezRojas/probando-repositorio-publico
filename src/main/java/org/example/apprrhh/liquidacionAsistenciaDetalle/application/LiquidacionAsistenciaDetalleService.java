package org.example.apprrhh.liquidacionAsistenciaDetalle.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistencia;
import org.example.apprrhh.liquidacionAsistencia.domain.LiquidacionAsistenciaRepository;

import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.ConsolidadoEmpleadoDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleDTO;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.dto.LiquidacionAsistenciaDetalleRequest;
import org.example.apprrhh.liquidacionAsistenciaDetalle.application.mapper.LiquidacionAsistenciaDetalleMapper;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalleRepository;
import org.example.apprrhh.liquidacionAsistenciaDetalle.infrastructure.LiquidacionAsistenciaDetalleException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;




@Service
@RequiredArgsConstructor
public class LiquidacionAsistenciaDetalleService {

    private final LiquidacionAsistenciaDetalleRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final LiquidacionAsistenciaRepository liquidacionRepository;
    private final LiquidacionAsistenciaDetalleMapper mapper;




    @Transactional
    public LiquidacionAsistenciaDetalleDTO crear(LiquidacionAsistenciaDetalleRequest request) {
        validarRequest(request);

        Empleado empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new LiquidacionAsistenciaDetalleException("Empleado no encontrado"));

        LiquidacionAsistencia liquidacion = liquidacionRepository.findById(request.idLiquidacionAsistencia())
                .orElseThrow(() -> new LiquidacionAsistenciaDetalleException("Liquidación no encontrada"));

        LiquidacionAsistenciaDetalle entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setLiquidacionAsistencia(liquidacion);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public LiquidacionAsistenciaDetalleDTO actualizar(Long id, LiquidacionAsistenciaDetalleRequest request) {
        validarRequest(request);

        LiquidacionAsistenciaDetalle existente = repository.findById(id)
                .orElseThrow(() -> new LiquidacionAsistenciaDetalleException("No existe detalle con ID " + id));

        mapper.updateFromRequest(request, existente);
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new LiquidacionAsistenciaDetalleException("No existe detalle con ID " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<LiquidacionAsistenciaDetalleDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<LiquidacionAsistenciaDetalleDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        if (!empleadoRepository.existsById(idEmpleado)) {
            throw new LiquidacionAsistenciaDetalleException("No existe empleado con ID " + idEmpleado);
        }
        return repository.findByEmpleado_IdEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public ConsolidadoEmpleadoDTO obtenerConsolidadoEmpleado(Long idEmpleado) {
        if (!empleadoRepository.existsById(idEmpleado)) {
            throw new LiquidacionAsistenciaDetalleException("No existe empleado con ID " + idEmpleado);
        }
        return repository.obtenerConsolidadoPorEmpleado(idEmpleado);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<ConsolidadoEmpleadoDTO> obtenerConsolidadoLiquidacion(Long idLiq, Pageable pageable) {
        if (!liquidacionRepository.existsById(idLiq)) {
            throw new LiquidacionAsistenciaDetalleException("No existe liquidación con ID " + idLiq);
        }
        return repository.obtenerConsolidadoPorLiquidacion(idLiq, pageable);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page
            <LiquidacionAsistenciaDetalleDTO> listarPorLiquidacion(Long idLiq, Pageable pageable) {
        if (!liquidacionRepository.existsById(idLiq)) {
            throw new LiquidacionAsistenciaDetalleException("No existe liquidación con ID " + idLiq);
        }
        return repository.findByLiquidacion_IdLiquidacionAsistencia(idLiq, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public LiquidacionAsistenciaDetalleDTO buscarPorLiquidacionYEmpleado(Long idLiq, Long idEmpleado) {
        return repository.findByLiquidacion_IdLiquidacionAsistenciaAndEmpleado_IdEmpleado(idLiq, idEmpleado)
                .map(mapper::toDTO)
                .orElseThrow(() -> new LiquidacionAsistenciaDetalleException(
                        "No existe detalle para liquidación " + idLiq + " y empleado " + idEmpleado));
    }
    private void validarRequest(LiquidacionAsistenciaDetalleRequest request) {
        if (request == null) {
            throw new LiquidacionAsistenciaDetalleException("El request no puede ser nulo");
        }
        if (request.idEmpleado() == null || request.idEmpleado() <= 0) {
            throw new LiquidacionAsistenciaDetalleException("El empleado es obligatorio y debe ser válido");
        }
        if (request.idLiquidacionAsistencia() == null || request.idLiquidacionAsistencia() <= 0) {
            throw new LiquidacionAsistenciaDetalleException("La liquidación es obligatoria y debe ser válida");
        }

        if (!liquidacionRepository.existsById(request.idLiquidacionAsistencia())) {
            throw new LiquidacionAsistenciaDetalleException("No existe liquidación con ID " + request.idLiquidacionAsistencia());
        }

        if (request.tardanzaMin() != null && request.tardanzaMin() < 0) {
            throw new LiquidacionAsistenciaDetalleException("Los minutos de tardanza no pueden ser negativos");
        }
        if (request.extraMin() != null && request.extraMin() < 0) {
            throw new LiquidacionAsistenciaDetalleException("Los minutos extra no pueden ser negativos");
        }
        if (request.descuentoMonto() != null && request.descuentoMonto() < 0) {
            throw new LiquidacionAsistenciaDetalleException("El monto de descuento no puede ser negativo");
        }
        if (request.extraMonto() != null && request.extraMonto() < 0) {
            throw new LiquidacionAsistenciaDetalleException("El monto extra no puede ser negativo");
        }
    }
}