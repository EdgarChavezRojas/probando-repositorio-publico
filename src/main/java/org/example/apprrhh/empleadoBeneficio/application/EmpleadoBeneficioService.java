package org.example.apprrhh.empleadoBeneficio.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioDTO;
import org.example.apprrhh.empleadoBeneficio.application.dto.EmpleadoBeneficioRequest;
import org.example.apprrhh.empleadoBeneficio.application.mapper.EmpleadoBeneficioMapper;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficio;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioId;
import org.example.apprrhh.empleadoBeneficio.domain.EmpleadoBeneficioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EmpleadoBeneficioService {

    private final EmpleadoBeneficioRepository repository;
    private final EmpleadoBeneficioMapper mapper;

    private static final String MSG_FECHA_FIN_ANTERIOR = "La fecha de fin no puede ser anterior a la fecha de inicio.";
    private static final String MSG_NO_EXISTE_EMPLEADO_BENEFICIO = "No existe el EmpleadoBeneficio";

    @Transactional
    public EmpleadoBeneficioDTO crear(EmpleadoBeneficioRequest request) {
        EmpleadoBeneficioRequest requestSanitizado = sanitizarRequest(request);
        if (requestSanitizado.fechaFin() != null && requestSanitizado.fechaFin().isBefore(requestSanitizado.fechaInicio())) {
            throw new IllegalArgumentException(MSG_FECHA_FIN_ANTERIOR);
        }
        EmpleadoBeneficio entity = mapper.toEntity(requestSanitizado);
        return mapper.toDTO(repository.save(entity));
    }
    @Transactional(readOnly = true)
    public Optional<EmpleadoBeneficioDTO> obtenerPorId(Long idEmpleado, Long idBeneficio) {
        return repository.findById(new EmpleadoBeneficioId(idEmpleado, idBeneficio))
                .map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<EmpleadoBeneficioDTO> listarTodos(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public EmpleadoBeneficioDTO update(Long idEmpleado, Long idBeneficio, EmpleadoBeneficioRequest request) {
        EmpleadoBeneficioRequest requestSanitizado = sanitizarRequest(request);
        EmpleadoBeneficioId id = new EmpleadoBeneficioId(idEmpleado, idBeneficio);
        EmpleadoBeneficio entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(MSG_NO_EXISTE_EMPLEADO_BENEFICIO));
        if (requestSanitizado.fechaFin() != null && requestSanitizado.fechaFin().isBefore(requestSanitizado.fechaInicio())) {
            throw new IllegalArgumentException(MSG_FECHA_FIN_ANTERIOR);
        }
        entity.setFechaInicio(requestSanitizado.fechaInicio());
        entity.setFechaFin(requestSanitizado.fechaFin());

        return mapper.toDTO(repository.save(entity));
    }
    @Transactional
    public void eliminar(Long idEmpleado, Long idBeneficio) {
        repository.deleteById(new EmpleadoBeneficioId(idEmpleado, idBeneficio));
    }
    private EmpleadoBeneficioRequest sanitizarRequest(EmpleadoBeneficioRequest request) {

        return new EmpleadoBeneficioRequest(
            request.idEmpleado(),
            request.idBeneficio(),
            request.fechaInicio(),
            request.fechaFin()
        );
    }
}