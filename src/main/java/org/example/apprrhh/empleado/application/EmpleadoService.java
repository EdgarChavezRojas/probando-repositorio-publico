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

import java.time.LocalDate;

import static org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS;

@Service
@RequiredArgsConstructor
public class EmpleadoService {
    private final EmpleadoRepository repository;
    private final EmpleadoMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public EmpleadoDTO crear(EmpleadoRequest req) {
        Empleado empleado = buildAndValidateEmpleado(null, req);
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
            throw new EmpleadoException("No se encontraron empleados con estado: %s".formatted(estado.name()));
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


    @Transactional
    public void cambiarEstado(Long id, EstadoEmpleado nuevoEstado) {
        Empleado empleado = repository.findById(id)
            .orElseThrow(() -> new EmpleadoException("Empleado no encontrado"));
        if (empleado.getEstado() == nuevoEstado) {
            throw new EmpleadoException("El empleado ya está en estado %s".formatted(nuevoEstado));
        }
        empleado.setEstado(nuevoEstado);
        repository.save(empleado);
        publisher.publishEvent(new EmpleadoEstadoEvent(empleado.getIdEmpleado(), nuevoEstado));
    }

    @Transactional
    public void eliminarLogico(Long id) {
        Empleado empleado = repository.findById(id)
            .orElseThrow(() -> new EmpleadoException("Empleado no encontrado"));
        if (empleado.getEstado() == EstadoEmpleado.RETIRADO) {
            throw new EmpleadoException("El empleado ya está retirado");
        }
        empleado.setEstado(EstadoEmpleado.RETIRADO);
        repository.save(empleado);
        publisher.publishEvent(new EmpleadoEstadoEvent(empleado.getIdEmpleado(), EstadoEmpleado.RETIRADO));
    }

    @Transactional
    public EmpleadoDTO update(Long id, EmpleadoRequest req)  {
        Empleado empleadoExistente = getById(id);
        if (empleadoExistente == null) {
            throw new EmpleadoException("Empleado no encontrado con id %d".formatted(id));
        }
        Empleado empleadoActualizado = buildAndValidateEmpleado(empleadoExistente, req);
        empleadoActualizado.setIdEmpleado(id); // Mantener el mismo id
        empleadoActualizado.setEstado(empleadoExistente.getEstado()); // Mantener el estado actual
        empleadoActualizado = repository.save(empleadoActualizado);
        return mapper.toDto(empleadoActualizado);
    }


    private Empleado buildAndValidateEmpleado(Empleado empleadoExistente, EmpleadoRequest req) {
        String safeNroDoc = sanitizeXSS(req.nroDoc());
        String safeTipoDoc = sanitizeXSS(req.tipoDoc());
        String safeGenero = req.genero() != null ? sanitizeXSS(req.genero()) : null;
        String safeTelefono =  sanitizeXSS(req.numeroTelefono()) ;
        EmpleadoRequest safeReq = new EmpleadoRequest(
            req.idSucursal(),
            req.idDepartamento(),
            req.idPuesto(),
            safeNroDoc,
            safeTipoDoc,
            req.fechaNac(),
            safeGenero,
            safeTelefono,
            req.fechaIngreso()
        );
        if (empleadoExistente == null ||
            !empleadoExistente.getNroDoc().equals(safeNroDoc) ||
            !empleadoExistente.getTipoDoc().equals(safeTipoDoc)) {
            validarDocUnico(safeNroDoc, safeTipoDoc);
        }
        validarFechas(safeReq.fechaNac(), safeReq.fechaIngreso());
        validarFormatoDocumento(safeReq.tipoDoc(), safeReq.nroDoc());
        Empleado empleado = empleadoExistente != null ? empleadoExistente : new Empleado();
        Empleado datosMapeados = mapper.toEntity(safeReq);
        empleado.setSucursal(datosMapeados.getSucursal());
        empleado.setDepartamento(datosMapeados.getDepartamento());
        empleado.setPuesto(datosMapeados.getPuesto());
        empleado.setNroDoc(safeNroDoc);
        empleado.setTipoDoc(safeTipoDoc);
        empleado.setFechaNac(safeReq.fechaNac());
        empleado.setGenero(safeGenero);
        empleado.setNumeroTelefono(safeTelefono);
        empleado.setFechaIngreso(safeReq.fechaIngreso());
        return empleado;
    }

    private void validarDocUnico(String nroDoc, String tipoDoc) {
        if (repository.existsByNroDocAndTipoDoc(nroDoc, tipoDoc)) {
            throw new EmpleadoException("Ya existe un empleado con ese tipo y número de documento");
        }
    }

    private void validarFechas(LocalDate fechaNac, LocalDate fechaIngreso) {
        if (fechaNac == null || fechaIngreso == null) {
            throw new EmpleadoException("Las fechas de nacimiento e ingreso son obligatorias");
        }
        if (fechaNac.isAfter(fechaIngreso)) {
            throw new EmpleadoException("La fecha de nacimiento no puede ser posterior a la fecha de ingreso");
        }
        if (fechaNac.isAfter(LocalDate.now().minusYears(18))) {
            throw new EmpleadoException("El empleado debe ser mayor de edad");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new EmpleadoException("La fecha de ingreso no puede ser futura");
        }
    }


    private void validarFormatoDocumento(String tipoDoc, String nroDoc) {
        // Ejemplo de validación simple, puedes expandir según país/tipo
        if (tipoDoc.equalsIgnoreCase("CI") && !nroDoc.matches("\\d{7,8}")) {
            throw new EmpleadoException("El número de CI debe tener 7 u 8 dígitos");
        }
        if (tipoDoc.equalsIgnoreCase("PASAPORTE") && nroDoc.length() < 6) {
            throw new EmpleadoException("El número de pasaporte es demasiado corto");
        }
    }

    private Empleado getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmpleadoException("Empleado no encontrado con id %d".formatted(id)));
    }
}