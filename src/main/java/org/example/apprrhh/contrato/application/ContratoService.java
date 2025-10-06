package org.example.apprrhh.contrato.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.example.apprrhh.contrato.application.mapper.ContratoMapper;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.contrato.domain.ContratoRepository;
import org.example.apprrhh.contrato.domain.EstadoContrato;
import org.example.apprrhh.contrato.infrastructure.ContratoException;
import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.notificacion.application.event.ContratoEstadoEvent;
import org.example.apprrhh.tipoContrato.adapters.out.TipoContratoJpaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ContratoService {

    private final ContratoRepository contratoRepo;
    private final EmpleadoJpaRepository empleadoRepo;
    private final TipoContratoJpaRepository tipoContratoRepo;
    private final ContratoMapper mapper;
    private final ApplicationEventPublisher publisher;



    @Transactional
    public ContratoDTO create(ContratoRequest request) {
        validarFechasYSalario(request);
        validarSolapamientoContrato(request.idEmpleado(), request.fechaInicio(), request.fechaFin(), null);
        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new ContratoException("Empleado no encontrado"));
        var tipo = tipoContratoRepo.findById(request.idTipoContrato())
                .orElseThrow(() -> new ContratoException("Tipo de contrato no encontrado"));
        var contrato = Contrato.builder()
                .empleado(empleado)
                .tipoContrato(tipo)
                .fechaInicio(request.fechaInicio())
                .fechaFin(request.fechaFin())
                .salario(request.salario())
                .estado(EstadoContrato.VIGENTE)
                .pdfContrato(request.pdfContrato())
                .build();
        contrato = contratoRepo.save(contrato);
        publisher.publishEvent(new ContratoEstadoEvent(
                contrato.getEmpleado().getIdEmpleado(),
                contrato.getIdContrato(),
                contrato.getEstado()
        ));
        return mapper.toDTO(contrato);
    }

    @Transactional(readOnly = true)
    public ContratoDTO get(Long id) {
        var contrato = contratoRepo.findById(id)
                .orElseThrow(() -> new ContratoException("Contrato no encontrado"));
        return mapper.toDTO(contrato);
    }

    @Transactional(readOnly = true)
    public Page<ContratoDTO> list(Pageable pageable) {
        return contratoRepo.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public ContratoDTO update(Long id, ContratoRequest request) {
        var contrato = contratoRepo.findById(id)
                .orElseThrow(() -> new ContratoException("Contrato no encontrado"));
        if (contrato.getEstado() != EstadoContrato.VIGENTE) {
            throw new ContratoException("Solo se pueden actualizar contratos VIGENTES");
        }
        validarFechasYSalario(request);
        validarSolapamientoContrato(request.idEmpleado(), request.fechaInicio(), request.fechaFin(), id);
        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new ContratoException("Empleado no encontrado"));
        var tipoContrato = tipoContratoRepo.findById(request.idTipoContrato())
                .orElseThrow(() -> new ContratoException("Tipo de contrato no encontrado"));
        contrato.setEmpleado(empleado);
        contrato.setTipoContrato(tipoContrato);
        contrato.setFechaInicio(request.fechaInicio());
        contrato.setFechaFin(request.fechaFin());
        contrato.setSalario(request.salario());
        contrato.setPdfContrato(request.pdfContrato());
        return mapper.toDTO(contratoRepo.save(contrato));
    }

    @Transactional
    public void delete(Long id) {
        if (!contratoRepo.existsById(id)) {
            throw new ContratoException("Contrato no encontrado");
        }
        contratoRepo.deleteById(id);
    }



    @Transactional
    public ContratoDTO finalizar(Long id) {
        var contrato = contratoRepo.findById(id)
                .orElseThrow(() -> new ContratoException("Contrato no encontrado"));

        if (contrato.getEstado() != EstadoContrato.VIGENTE) {
            throw new ContratoException("Solo contratos VIGENTES pueden finalizarse");
        }

        var hoy = LocalDate.now();
        if (hoy.isBefore(contrato.getFechaInicio())) {
            throw new ContratoException("No se puede finalizar antes de la fecha de inicio");
        }

        contrato.setEstado(EstadoContrato.RESCINDIDO);
        contrato.setFechaFin(hoy);

        contrato = contratoRepo.save(contrato);
        publisher.publishEvent(new ContratoEstadoEvent(
                contrato.getEmpleado().getIdEmpleado(),
                contrato.getIdContrato(),
                contrato.getEstado()
        ));
        return mapper.toDTO(contrato);
    }

    @Transactional
    public ContratoDTO renovar(Long id, ContratoRequest request) {
        validarFechasYSalario(request);
        validarSolapamientoContrato(request.idEmpleado(), request.fechaInicio(), request.fechaFin(), null);
        var anterior = contratoRepo.findById(id)
                .orElseThrow(() -> new ContratoException("Contrato anterior no encontrado"));
        if (anterior.getEstado() != EstadoContrato.VIGENTE) {
            throw new ContratoException("Solo contratos VIGENTES pueden renovarse");
        }
        if (request.fechaInicio().isBefore(anterior.getFechaInicio())) {
            throw new ContratoException("La renovación no puede iniciar antes que el contrato anterior");
        }
        anterior.setEstado(EstadoContrato.FINALIZADO);
        anterior.setFechaFin(request.fechaInicio().minusDays(1));
        anterior = contratoRepo.save(anterior);
        publisher.publishEvent(new ContratoEstadoEvent(
                anterior.getEmpleado().getIdEmpleado(),
                anterior.getIdContrato(),
                anterior.getEstado()
        ));
        var nuevo = Contrato.builder()
                .empleado(empleadoRepo.findById(request.idEmpleado()).orElseThrow(() -> new ContratoException("Empleado no encontrado")))
                .tipoContrato(tipoContratoRepo.findById(request.idTipoContrato()).orElseThrow(() -> new ContratoException("Tipo de contrato no encontrado")))
                .fechaInicio(request.fechaInicio())
                .fechaFin(request.fechaFin())
                .salario(request.salario())
                .estado(EstadoContrato.VIGENTE)
                .pdfContrato(request.pdfContrato())
                .build();
        nuevo = contratoRepo.save(nuevo);
        publisher.publishEvent(new ContratoEstadoEvent(
                nuevo.getEmpleado().getIdEmpleado(),
                nuevo.getIdContrato(),
                nuevo.getEstado()
        ));
        return mapper.toDTO(nuevo);
    }



    @Transactional(readOnly = true)
    public Page<ContratoDTO> buscarPorNombre(String dato, Pageable pageable) {
        return contratoRepo.findByEmpleadoNombre(dato, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ContratoDTO> historialPorEmpleado(Long empleadoId,Pageable pageable) {
        return contratoRepo.findByEmpleadoId(empleadoId, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ContratoDTO> vigentes(Pageable pageable) {
        return contratoRepo.findByEstado(EstadoContrato.VIGENTE, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<ContratoDTO> porVencer(int dias, Pageable pageable) {
        var limite = LocalDate.now().plusDays(dias);
        return contratoRepo.findPorVencerHasta(limite, pageable).map(mapper::toDTO);
    }
    private void validarFechasYSalario(ContratoRequest request) {
        if (request.fechaFin() != null && !request.fechaFin().isAfter(request.fechaInicio())) {
            throw new ContratoException("La fecha de fin debe ser posterior a la fecha de inicio");
        }
        if (request.salario() == null || request.salario().signum() <= 0) {
            throw new ContratoException("El salario debe ser positivo");
        }
    }

    private void validarSolapamientoContrato(Long idEmpleado, LocalDate fechaInicio, LocalDate fechaFin, Long idContratoExcluir) {
        var contratosVigentes = contratoRepo.findByEmpleadoId(idEmpleado, Pageable.unpaged())
                .stream()
                .filter(c -> c.getEstado() == EstadoContrato.VIGENTE)
                .filter(c -> !c.getIdContrato().equals(idContratoExcluir))
                .toList();
        for (var c : contratosVigentes) {
            LocalDate inicioExistente = c.getFechaInicio();
            LocalDate finExistente = c.getFechaFin();
            boolean solapa = (finExistente == null || !fechaInicio.isAfter(finExistente)) &&
                    (fechaFin == null || !fechaFin.isBefore(inicioExistente));
            if (solapa) {
                throw new ContratoException("Ya existe un contrato vigente para este empleado en el rango de fechas especificado");
            }
        }
    }
}