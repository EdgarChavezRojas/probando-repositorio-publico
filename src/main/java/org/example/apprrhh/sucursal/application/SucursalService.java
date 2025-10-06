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
import org.example.apprrhh.shared.infrastructure.ValidationUtils;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
public class SucursalService {
    private final SucursalRepository repository;
    private final SucursalMapper mapper;

    @Transactional
    public void activarSucursal(Long id) {
        Sucursal sucursal = repository.findById(id)
            .orElseThrow(() -> new SucursalBusinessException("Sucursal no encontrada"));
        if (Boolean.TRUE.equals(sucursal.getEstado())) {
            throw new SucursalBusinessException("La sucursal ya está activa");
        }
        sucursal.setEstado(true);
        repository.save(sucursal);
    }


    @Transactional
    public void eliminar(Long id) {
        Sucursal sucursal = repository.findById(id)
            .orElseThrow(() -> new SucursalBusinessException("Sucursal no encontrada"));
        if (Boolean.FALSE.equals(sucursal.getEstado())) {
            throw new SucursalBusinessException("No se puede eliminar una sucursal inactiva");
        }
        sucursal.setEstado(false);
        repository.save(sucursal);
    }

    @Transactional
    public SucursalDTO crear(SucursalRequest request) {
        SucursalRequest safeRequest = sanitizeRequest(request);
        validateSucursalBusinessRules(safeRequest);
        // Validación de unicidad
        if (repository.findByNombreAndDireccionAndCiudadAndPais(
                safeRequest.nombre(), safeRequest.direccion(), safeRequest.ciudad(), safeRequest.pais()
        ).isPresent()) {
            throw new SucursalBusinessException("Ya existe una sucursal con los mismos datos clave");
        }
        Sucursal sucursal = mapper.toEntity(safeRequest);
        sucursal.setEstado(true); // Por defecto activa
        return mapper.toDto(repository.save(sucursal));
    }

    @Transactional
    public SucursalDTO actualizar(Long id, SucursalRequest request) {
        SucursalRequest safeRequest = sanitizeRequest(request);
        validateSucursalBusinessRules(safeRequest);
        Sucursal existente = repository.findById(id)
                .orElseThrow(() -> new SucursalBusinessException("Sucursal no encontrada"));
        if (Boolean.FALSE.equals(existente.getEstado())) {
            throw new SucursalBusinessException("No se puede modificar una sucursal inactiva");
        }
        repository.findByNombreAndDireccionAndCiudadAndPais(
                safeRequest.nombre(), safeRequest.direccion(), safeRequest.ciudad(), safeRequest.pais()
        ).ifPresent(otra -> {
            if (!otra.getIdSucursal().equals(id)) {
                throw new SucursalBusinessException("Ya existe otra sucursal con los mismos datos clave");
            }
        });
        mapper.updateEntityFromRequest(safeRequest, existente);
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

        List<String> paisesValidos = List.of("México", "Estados Unidos", "Canadá", "España", "Argentina", "Colombia", "Chile", "Perú", "Brasil", "Reino Unido");
        return paisesValidos.contains(pais);
    }
    private SucursalRequest sanitizeRequest(SucursalRequest request) {
        String nombre = ValidationUtils.sanitizeXSS(request.nombre());
        String direccion = ValidationUtils.sanitizeXSS(request.direccion());
        String ciudad = ValidationUtils.sanitizeXSS(request.ciudad());
        String pais = ValidationUtils.sanitizeXSS(request.pais());
        Boolean estado = request.estado();
        return new SucursalRequest(nombre, direccion, ciudad, pais, estado);
    }
}
