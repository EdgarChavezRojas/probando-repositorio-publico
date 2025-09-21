package org.example.apprrhh.sucursal.application;

import org.example.apprrhh.sucursal.infrastructure.SucursalBusinessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.sucursal.application.dto.SucursalDTO;
import org.example.apprrhh.sucursal.application.dto.SucursalRequest;
import org.example.apprrhh.sucursal.application.mapper.SucursalMapper;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
public class SucursalService {
    private final SucursalRepository repository;
    private final SucursalMapper mapper;

    @Transactional
    public SucursalDTO crear(SucursalRequest request) {
        validateSucursalBusinessRules(request);
        Sucursal sucursal = mapper.toEntity(request);
        return mapper.toDto(repository.save(sucursal));
    }

    @Transactional
    public SucursalDTO actualizar(Long id, SucursalRequest request) {
        validateSucursalBusinessRules(request);
        Sucursal existente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada"));
        mapper.updateEntityFromRequest(request, existente);
        return mapper.toDto(repository.save(existente));
    }

    @Transactional(readOnly = true)
    public Page<SucursalDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public SucursalDTO obtenerPorId(Long id) {
        return repository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada"));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.deleteById(id);
    }



    private void validateSucursalBusinessRules(SucursalRequest request) {
        // Validar formato de ciudad (solo letras y espacios)
        if (!request.ciudad().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+")) {
            throw new SucursalBusinessException(
                    "La ciudad solo puede contener letras y espacios"
            );
        }

        // Validar que el país sea válido (podría ser contra una lista de países)
        if (!esPaisValido(request.pais())) {
            throw new SucursalBusinessException(
                    "El país especificado no es válido"
            );
        }

    }

    private boolean esPaisValido(String pais) {

        List<String> paisesValidos = List.of("México", "Estados Unidos", "Canadá", "España");
        return paisesValidos.contains(pais);
    }
}
