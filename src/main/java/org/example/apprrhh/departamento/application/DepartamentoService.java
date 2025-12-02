package org.example.apprrhh.departamento.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
import org.example.apprrhh.departamento.application.mapper.DepartamentoMapper;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.example.apprrhh.departamento.infrastructure.DepartamentoException;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartamentoService {

    private final DepartamentoRepository repository;
    private final DepartamentoMapper mapper;
    private final EmpleadoRepository empleadoRepository;

    private static final String MSG_DEPARTAMENTO_NO_ENCONTRADO = "Departamento no encontrado";
    private static final String MSG_JEFE_NO_ENCONTRADO = "Jefe no encontrado: ";
    private static final String MSG_DEPARTAMENTO_YA_ACTIVO = "El departamento ya está activo";
    private static final String MSG_DEPARTAMENTO_INACTIVO = "No se puede eliminar un departamento inactivo";
    private static final String MSG_JEFE_DEBE_PERTENECER = "El jefe debe pertenecer al departamento";
    private static final String MSG_NOMBRE_DUPLICADO = "Ya existe un departamento con ese nombre";

    @Transactional
    public DepartamentoDTO create(DepartamentoRequest request) {
        DepartamentoRequest requestSanitizado = sanitizarRequest(request);
        validarNombreUnico(requestSanitizado.nombre());
        Departamento depto = mapper.toEntity(requestSanitizado);

        if (requestSanitizado.idJefe() != null) {
            depto.setJefe(empleadoRepository.findById(requestSanitizado.idJefe())
                .orElseThrow(() -> new DepartamentoException(MSG_JEFE_NO_ENCONTRADO + requestSanitizado.idJefe())));
        } else {
            depto.setJefe(null);
        }
        depto.setEstado(false); // Activo por defecto
        return mapper.toDto(repository.save(depto));
    }

    @Transactional(readOnly = true)
    public DepartamentoDTO findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new DepartamentoException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
    }

    @Transactional(readOnly = true)
    public Page<DepartamentoDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDto);
    }

    @Transactional
    public DepartamentoDTO update(Long id, DepartamentoRequest request) {
        DepartamentoRequest requestSanitizado = sanitizarRequest(request);
        var depto = repository.findById(id)
                .orElseThrow(() -> new DepartamentoException(MSG_DEPARTAMENTO_NO_ENCONTRADO));

        if (!depto.getNombre().equals(request.nombre())) {
            validarNombreUnico(request.nombre());
        }
        depto.setNombre(requestSanitizado.nombre());
        depto.setDescripcion(requestSanitizado.descripcion());
        // Asignar jefe solo si se envía idJefe
        if (requestSanitizado.idJefe() != null) {
            depto.setJefe(empleadoRepository.findById(requestSanitizado.idJefe())
                .orElseThrow(() -> new DepartamentoException(MSG_JEFE_NO_ENCONTRADO + requestSanitizado.idJefe())));
        } else {
            depto.setJefe(null);
        }
        return mapper.toDto(repository.save(depto));
    }

    @Transactional(readOnly = true)
    public List<DepartamentoDTO> findByName(String nombre) {
        List<Departamento> departamentos = repository.findByNombre(nombre);
        return departamentos.stream()
                .map(mapper::toDto)
                .toList();
    }
    @Transactional
    public void activar(Long id) {
        Departamento depto = repository.findById(id)
            .orElseThrow(() -> new DepartamentoException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
        if (Boolean.TRUE.equals(depto.getEstado())) {
            throw new DepartamentoException(MSG_DEPARTAMENTO_YA_ACTIVO);
        }
        depto.setEstado(true);
        repository.save(depto);
    }

    @Transactional
    public void delete(Long id) {
        Departamento depto = repository.findById(id)
            .orElseThrow(() -> new DepartamentoException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
        if (Boolean.FALSE.equals(depto.getEstado())) {
            throw new DepartamentoException(MSG_DEPARTAMENTO_INACTIVO);
        }
        depto.setEstado(false); // Eliminación lógica
        repository.save(depto);
    }

    @Transactional
    public void asignarJefe(Long idDepartamento, Long idJefe) {
        Departamento depto = repository.findById(idDepartamento)
            .orElseThrow(() -> new DepartamentoException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
        var jefe = empleadoRepository.findById(idJefe)
            .orElseThrow(() -> new DepartamentoException(MSG_JEFE_NO_ENCONTRADO + idJefe));
        // Validación opcional: jefe debe estar en el departamento
        if (depto.getEmpleados() != null && !depto.getEmpleados().contains(jefe)) {
            throw new DepartamentoException(MSG_JEFE_DEBE_PERTENECER);
        }
        depto.setJefe(jefe);
        repository.save(depto);
    }

    private void validarNombreUnico(String nombre) {
        if (repository.existsByNombre(nombre)) {
            throw new DepartamentoException(MSG_NOMBRE_DUPLICADO);
        }
    }

    DepartamentoRequest sanitizarRequest(DepartamentoRequest request) {
        String nombreSanitizado = ValidationUtils.sanitizeXSS(request.nombre());
        String descripcionSanitizada = ValidationUtils.sanitizeXSS(request.descripcion());
        return new DepartamentoRequest(
            nombreSanitizado,
            descripcionSanitizada,
            request.idJefe()
        );
    }
}