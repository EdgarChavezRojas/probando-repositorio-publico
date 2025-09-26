package org.example.apprrhh.empleado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.application.dto.EmpleadoDTO;
import org.example.apprrhh.empleado.application.dto.EmpleadoRequest;
import org.example.apprrhh.empleado.application.mapper.EmpleadoMapper;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.empleado.infrastructure.EmpleadoException;
import org.example.apprrhh.notificacion.application.event.EmpleadoEstadoEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@Service
@RequiredArgsConstructor
public class EmpleadoService {
    private final EmpleadoRepository repository;
    private final EmpleadoMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public EmpleadoDTO crear(EmpleadoRequest req) {

        String safeNroDoc = sanitizeXSS(req.nroDoc());
        String safeTipoDoc = sanitizeXSS(req.tipoDoc());
        String safeGenero = req.genero() != null ? sanitizeXSS(req.genero()) : null;

        EmpleadoRequest safeReq = new EmpleadoRequest(
            req.idSucursal(),
            req.idDepartamento(),
            req.idPuesto(),
            safeNroDoc,
            safeTipoDoc,
            req.fechaNac(),
            safeGenero,
            req.fechaIngreso()
        );
        validarDocUnico(safeReq.nroDoc(), Pageable.unpaged());
        var empleado = mapper.toEntity(safeReq);
        empleado.setEstado(EstadoEmpleado.VIGENTE);
        empleado = repository.save(empleado);
        publisher.publishEvent(new EmpleadoEstadoEvent(empleado.getIdEmpleado(), empleado.getEstado()));
        return mapper.toDto(empleado);
    }
    @Transactional(readOnly = true)
    public EmpleadoDTO obtener(Long id) {
        return mapper.toDto(getById(id));
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDto);
    }
    @Transactional
    public void eliminar(Long id) {
        var empleado = getById(id);
        if (empleado.getEstado() == EstadoEmpleado.VIGENTE) {
            throw new EmpleadoException("No se puede eliminar un empleado vigente");
        }
        repository.deleteById(id);
    }

    @Transactional
    public EmpleadoDTO activar(Long id) {
        var e = getById(id);
        if (e.getEstado() == EstadoEmpleado.RETIRADO) {
            throw new EmpleadoException("No se puede activar un empleado retirado");
        }
        e.setEstado(EstadoEmpleado.VIGENTE);
        e = repository.save(e);
        publisher.publishEvent(new EmpleadoEstadoEvent(e.getIdEmpleado(), e.getEstado()));
        return mapper.toDto(e);
    }
    @Transactional
    public EmpleadoDTO suspender(Long id) {
        var e = getById(id);
        if (e.getEstado() != EstadoEmpleado.VIGENTE) {
            throw new EmpleadoException("Solo se puede suspender empleados vigentes");
        }
        e.setEstado(EstadoEmpleado.SUSPENDIDO);
        e = repository.save(e);
        publisher.publishEvent(new EmpleadoEstadoEvent(e.getIdEmpleado(), e.getEstado()));
        return mapper.toDto(e);
    }
    @Transactional
    public EmpleadoDTO retirar(Long id) {
        var e = getById(id);
        if (e.getEstado() == EstadoEmpleado.RETIRADO) {
            throw new EmpleadoException("El empleado ya está retirado");
        }
        e.setEstado(EstadoEmpleado.RETIRADO);
        e = repository.save(e);
        publisher.publishEvent(new EmpleadoEstadoEvent(e.getIdEmpleado(), e.getEstado()));
        return mapper.toDto(e);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoDTO> buscarPorEstado(EstadoEmpleado estado, Pageable pageable) {
        if (estado == null) {
            throw new EmpleadoException("El estado no puede ser nulo");
        }

        var empleados = repository.findByEstado(estado, pageable);

        if (empleados.isEmpty()) {
            throw new EmpleadoException("No se encontraron empleados con estado: " + estado.name());
        }

        return empleados
                .map(mapper::toDto)
                ;
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoDTO> buscarPorDepartamento(String nombre, Pageable pageable) {
        return repository.findByDepartamentoNombreContainingIgnoreCase(nombre, pageable)
                .map(mapper::toDto);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoDTO> buscarPorSucursal(String nombre, Pageable pageable) {
        return repository.findBySucursalNombreContainingIgnoreCase(nombre, pageable)
                .map(mapper::toDto);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoDTO> buscarPorNroDoc(String nroDoc, Pageable pageable) {

        return repository.findByNroDoc(nroDoc, pageable).map(mapper::toDto);
    }


    private void validarDocUnico(String nroDoc, Pageable pageable) {
        if (!repository.findByNroDoc(nroDoc, pageable).isEmpty()) {
            throw new EmpleadoException("Ya existe un empleado con documento " + ": " + nroDoc);
        }
    }

    private Empleado getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmpleadoException("Empleado no encontrado con id " + id));
    }
}