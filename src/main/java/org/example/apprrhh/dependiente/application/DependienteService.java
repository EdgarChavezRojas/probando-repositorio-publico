package org.example.apprrhh.dependiente.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.dependiente.application.dto.DependienteDTO;
import org.example.apprrhh.dependiente.application.dto.DependienteRequest;
import org.example.apprrhh.dependiente.application.mapper.DependienteMapper;
import org.example.apprrhh.dependiente.domain.Dependiente;
import org.example.apprrhh.dependiente.domain.DependienteRepository;
import org.example.apprrhh.dependiente.infrastructure.DependienteException;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.tipoDependiente.domain.TipoDependienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DependienteService {

    private final DependienteRepository repository;
    private final DependienteMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final TipoDependienteRepository tipoRepository;

    private void validarRequest(DependienteRequest request) {
        if (request.fechaNacimiento().isAfter(java.time.LocalDate.now())) {
            throw new DependienteException("La fecha de nacimiento no puede ser futura");
        }
        if (request.nroDoc() != null && request.nroDoc().length() < 5) {
            throw new DependienteException("El número de documento es demasiado corto");
        }
    }

    @Transactional
    public DependienteDTO crear(DependienteRequest request) {
        validarRequest(request);
        Dependiente entity = mapper.toEntity(request);
        entity.setEmpleado(empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new DependienteException("Empleado no encontrado")));
        entity.setTipoDependiente(tipoRepository.findById(request.idTipoDep())
                .orElseThrow(() -> new DependienteException("Tipo de dependiente no encontrado")));
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public DependienteDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new DependienteException("Dependiente no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<DependienteDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public DependienteDTO actualizar(Long id, DependienteRequest request) {
        validarRequest(request);
        Dependiente existente = repository.findById(id)
                .orElseThrow(() -> new DependienteException("Dependiente no encontrado"));
        mapper.updateFromRequest(request, existente);
        existente.setEmpleado(empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new DependienteException("Empleado no encontrado")));
        existente.setTipoDependiente(tipoRepository.findById(request.idTipoDep())
                .orElseThrow(() -> new DependienteException("Tipo de dependiente no encontrado")));
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new DependienteException("Dependiente no encontrado");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<DependienteDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<DependienteDTO> listarBeneficiarios(Pageable pageable) {
        return repository.findBeneficiarios(pageable).map(mapper::toDTO);
    }
}