package org.example.apprrhh.excepcionHorario.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioDTO;
import org.example.apprrhh.excepcionHorario.application.dto.ExcepcionHorarioRequest;
import org.example.apprrhh.excepcionHorario.application.mapper.ExcepcionHorarioMapper;
import org.example.apprrhh.excepcionHorario.domain.ExcepcionHorarioRepository;
import org.example.apprrhh.excepcionHorario.infrastructure.ExcepcionHorarioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcepcionHorarioService {

    private final ExcepcionHorarioRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final ExcepcionHorarioMapper mapper;



    @Transactional
    public ExcepcionHorarioDTO crear(ExcepcionHorarioRequest request) {
        validar(request);
        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new ExcepcionHorarioException("Empleado no encontrado"));
        var entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public ExcepcionHorarioDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ExcepcionHorarioException("Excepción no encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<ExcepcionHorarioDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public ExcepcionHorarioDTO update(Long id, ExcepcionHorarioRequest request) {
        validar(request);
        var entity = repository.findById(id)
                .orElseThrow(() -> new ExcepcionHorarioException("Excepción no encontrada"));

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new ExcepcionHorarioException("Empleado no encontrado"));

        entity.setEmpleado(empleado);
        entity.setFecha(request.fecha());
        entity.setHoraInicio(request.horaInicio());
        entity.setHoraFin(request.horaFin());
        entity.setMotivo(request.motivo());

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ExcepcionHorarioException("La excepción no existe");
        }
        repository.deleteById(id);
    }

    private void validar(ExcepcionHorarioRequest request) {
        if (request.horaInicio() != null && request.horaFin() == null ||
                request.horaFin() != null && request.horaInicio() == null) {
            throw new ExcepcionHorarioException("Si se especifica horaInicio u horaFin, ambos deben estar presentes");
        }
        if (request.horaInicio() != null && request.horaInicio().isAfter(request.horaFin())) {
            throw new ExcepcionHorarioException("horaInicio no puede ser mayor a horaFin");
        }
    }
}