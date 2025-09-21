package org.example.apprrhh.departamento.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.departamento.application.dto.DepartamentoDTO;
import org.example.apprrhh.departamento.application.dto.DepartamentoRequest;
import org.example.apprrhh.departamento.application.mapper.DepartamentoMapper;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.example.apprrhh.departamento.infrastructure.DepartamentoException;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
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
    @Transactional
    public DepartamentoDTO create(DepartamentoRequest request) {
        validarNombreUnico(request.nombre());
        Departamento depto = mapper.toEntity(request);
        return mapper.toDto(repository.save(depto));
    }

    @Transactional(readOnly = true)
    public DepartamentoDTO findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new DepartamentoException("Departamento no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<DepartamentoDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDto)
                ;
    }

    @Transactional
    public DepartamentoDTO update(Long id, DepartamentoRequest request) {
        var depto = repository.findById(id)
                .orElseThrow(() -> new DepartamentoException("Departamento no encontrado"));

        if (!depto.getNombre().equals(request.nombre())) {
            validarNombreUnico(request.nombre());
        }
        depto.setNombre(request.nombre());
        depto.setDescripcion(request.descripcion());
        depto.setJefe(empleadoRepository.findById(request.idJefe()).orElseThrow(
                () -> new DepartamentoException("Jefe no encontrado" + request.idJefe()
        )));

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
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new DepartamentoException("Departamento no encontrado");
        }
        repository.deleteById(id);
    }


    private void validarNombreUnico(String nombre) {
        if (repository.existsByNombre(nombre)) {
            throw new DepartamentoException("Ya existe un departamento con ese nombre");
        }
    }
}