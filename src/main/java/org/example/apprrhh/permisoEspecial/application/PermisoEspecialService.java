package org.example.apprrhh.permisoEspecial.application;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialDTO;
import org.example.apprrhh.permisoEspecial.application.dto.PermisoEspecialRequest;
import org.example.apprrhh.permisoEspecial.application.mapper.PermisoEspecialMapper;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecial;
import org.example.apprrhh.permisoEspecial.domain.PermisoEspecialRepository;
import org.example.apprrhh.permisoEspecial.infrastructure.PermisoEspecialException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PermisoEspecialService {

    private final PermisoEspecialRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final PermisoEspecialMapper mapper;

    @Transactional
    public PermisoEspecialDTO create(@Valid PermisoEspecialRequest request) {
        validarRequest(request);

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new PermisoEspecialException("Empleado no encontrado"));

        PermisoEspecial entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<PermisoEspecialDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public PermisoEspecialDTO findById(Long id) {
        return repository.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new PermisoEspecialException("Permiso especial no encontrado"));
    }

    @Transactional
    public PermisoEspecialDTO update(Long id, @Valid PermisoEspecialRequest request) {
        validarRequest(request);

        PermisoEspecial entity = repository.findById(id)
                .orElseThrow(() -> new PermisoEspecialException("Permiso especial no encontrado"));

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new PermisoEspecialException("Empleado no encontrado"));

        entity.setEmpleado(empleado);
        entity.setTipo(request.tipo());
        entity.setDesde(request.desde());
        entity.setHasta(request.hasta());
        entity.setVentanaInicio(request.ventanaInicio());
        entity.setVentanaFin(request.ventanaFin());
        entity.setDiasSemana(request.diasSemana());
        entity.setGoceHaberes(request.goceHaberes());
        entity.setAprobadoPor(request.aprobadoPor());

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new PermisoEspecialException("No existe el permiso especial a eliminar");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<PermisoEspecialDTO> findByEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleadoId(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<PermisoEspecialDTO> findByRangoFecha(LocalDate desde, LocalDate hasta, Pageable pageable) {
        if (desde.isAfter(hasta)) {
            throw new PermisoEspecialException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        return repository.findByRangoFecha(desde, hasta, pageable).map(mapper::toDTO);
    }

    private void validarRequest(PermisoEspecialRequest request) {
        if (request.desde().isAfter(request.hasta())) {
            throw new PermisoEspecialException("La fecha de inicio no puede ser posterior a la fecha fin");
        }

        if (request.ventanaInicio() != null && request.ventanaFin() != null) {
            if (request.ventanaInicio().isAfter(request.ventanaFin())) {
                throw new PermisoEspecialException("La hora de inicio no puede ser posterior a la hora fin");
            }
        }

        if (request.diasSemana().stream().anyMatch(d -> d < 0 || d > 6)) {
            throw new PermisoEspecialException("Los días de la semana deben estar entre 0 y 6");
        }
    }
}