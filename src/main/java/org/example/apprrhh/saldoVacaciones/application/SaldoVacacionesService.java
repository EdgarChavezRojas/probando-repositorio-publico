package org.example.apprrhh.saldoVacaciones.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.politicaVacaciones.adapters.out.PoliticaVacacionesJpaRepository;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesDTO;
import org.example.apprrhh.saldoVacaciones.application.dto.SaldoVacacionesRequest;
import org.example.apprrhh.saldoVacaciones.application.mapper.SaldoVacacionesMapper;
import org.example.apprrhh.saldoVacaciones.domain.SaldoVacacionesRepository;
import org.example.apprrhh.saldoVacaciones.infrastructure.SaldoVacacionesException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
@Service
@RequiredArgsConstructor
public class SaldoVacacionesService {

    private final SaldoVacacionesRepository repository;
    private final EmpleadoJpaRepository empleadoRepo;
    private final PoliticaVacacionesJpaRepository politicaRepo;
    private final SaldoVacacionesMapper mapper;



    @Transactional
    public SaldoVacacionesDTO crear(SaldoVacacionesRequest request) {
        validarRequest(request);

        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SaldoVacacionesException("Empleado no encontrado"));
        var politica = politicaRepo.findById(request.idPolitica())
                .orElseThrow(() -> new SaldoVacacionesException("Política no encontrada"));

        var entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setPolitica(politica);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public SaldoVacacionesDTO actualizar(Long id, SaldoVacacionesRequest request) {
        validarRequest(request);

        var existente = repository.findById(id)
                .orElseThrow(() -> new SaldoVacacionesException("No existe saldo con ID " + id));

        mapper.updateFromRequest(request, existente);

        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new SaldoVacacionesException("Empleado no encontrado"));
        var politica = politicaRepo.findById(request.idPolitica())
                .orElseThrow(() -> new SaldoVacacionesException("Política no encontrada"));

        existente.setEmpleado(empleado);
        existente.setPolitica(politica);

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new SaldoVacacionesException("No existe saldo con ID " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public SaldoVacacionesDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new SaldoVacacionesException("No existe saldo con ID " + id));
    }

    @Transactional
    public Page<SaldoVacacionesDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public Page<SaldoVacacionesDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional
    public SaldoVacacionesDTO buscarPorEmpleadoYAnio(Long idEmpleado, Integer anio) {
        return repository.findByEmpleadoAndAnio(idEmpleado, anio)
                .map(mapper::toDTO)
                .orElseThrow(() -> new SaldoVacacionesException("No se encontró saldo para ese empleado y año"));
    }

    private void validarRequest(SaldoVacacionesRequest request) {
        try {
            ValidationUtils.validarRangoInt(request.anio(), 2000, 2100, "anio");
            ValidationUtils.isTrue(request.diasTomados() <= request.diasAsignados(), "Los días tomados no pueden ser mayores a los asignados");
        } catch (IllegalArgumentException e) {
            throw new SaldoVacacionesException(e.getMessage());
        }
    }
}