package org.example.apprrhh.horarioEmpleado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboralRepository;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoDTO;
import org.example.apprrhh.horarioEmpleado.application.dto.HorarioEmpleadoRequest;
import org.example.apprrhh.horarioEmpleado.application.mapper.HorarioEmpleadoMapper;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleado;
import org.example.apprrhh.horarioEmpleado.domain.HorarioEmpleadoRepository;
import org.example.apprrhh.horarioEmpleado.infrastructure.HorarioEmpleadoException;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistenciaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HorarioEmpleadoService {

    private final HorarioEmpleadoRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final CalendarioLaboralRepository calendarioRepository;
    private final ReglaAsistenciaRepository reglaRepository;
    private final HorarioEmpleadoMapper mapper;



    @Transactional
    public HorarioEmpleadoDTO crear(HorarioEmpleadoRequest request) {
        validar(request);

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new HorarioEmpleadoException("Empleado no encontrado"));
        var calendario = calendarioRepository.findById(request.idCal())
                .orElseThrow(() -> new HorarioEmpleadoException("Calendario laboral no encontrado"));
        var regla = reglaRepository.findById(request.idRegla())
                .orElseThrow(() -> new HorarioEmpleadoException("Regla de asistencia no encontrada"));

        HorarioEmpleado entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setCalendarioLaboral(calendario);
        entity.setReglaAsistencia(regla);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public HorarioEmpleadoDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new HorarioEmpleadoException("Horario no encontrado"));
    }

    @Transactional(readOnly = true)
    public Page<HorarioEmpleadoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public HorarioEmpleadoDTO update(Long id, HorarioEmpleadoRequest request) {
        validar(request);

        var entity = repository.findById(id)
                .orElseThrow(() -> new HorarioEmpleadoException("Horario no encontrado"));

        var empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new HorarioEmpleadoException("Empleado no encontrado"));
        var calendario = calendarioRepository.findById(request.idCal())
                .orElseThrow(() -> new HorarioEmpleadoException("Calendario laboral no encontrado"));
        var regla = reglaRepository.findById(request.idRegla())
                .orElseThrow(() -> new HorarioEmpleadoException("Regla de asistencia no encontrada"));

        entity.setEmpleado(empleado);
        entity.setCalendarioLaboral(calendario);
        entity.setReglaAsistencia(regla);
        entity.setDiaSemana(request.diaSemana());
        entity.setHoraInicio(request.horaInicio());
        entity.setHoraFin(request.horaFin());
        entity.setToleranciaMinOverride(request.toleranciaMinOverride());
        entity.setObligatorio(request.obligatorio());

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new HorarioEmpleadoException("El horario no existe");
        }
        repository.deleteById(id);
    }
    private void validar(HorarioEmpleadoRequest request) {
        if (request.horaInicio().isAfter(request.horaFin())) {
            throw new HorarioEmpleadoException("La hora de inicio no puede ser mayor o igual que la de fin");
        }
        if (request.diaSemana() < 0 || request.diaSemana() > 6) {
            throw new HorarioEmpleadoException("El día de la semana debe estar entre 0 y 6");
        }
        if (request.toleranciaMinOverride() != null && request.toleranciaMinOverride() < 0) {
            throw new HorarioEmpleadoException("La tolerancia debe ser mayor o igual a 0");
        }
    }
}