package org.example.apprrhh.marcacion.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionRequest;
import org.example.apprrhh.marcacion.application.dto.MarcacionDTO;
import org.example.apprrhh.marcacion.application.dto.MarcacionRequest;
import org.example.apprrhh.marcacion.application.mapper.MarcacionMapper;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.MarcacionRepository;
import org.example.apprrhh.marcacion.domain.OrigenMarcacion;
import org.example.apprrhh.marcacion.domain.TipoMarcacion;
import org.example.apprrhh.marcacion.infrastructure.MarcacionBusinessException;
import org.example.apprrhh.reglaAsistencia.application.ReglaAsistenciaService;
import org.example.apprrhh.reglaAsistencia.domain.ResultadoAsistencia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarcacionService {

    private final MarcacionRepository repository;
    private final EmpleadoJpaRepository empleadoRepository;
    private final MarcacionMapper mapper;
    private final ReglaAsistenciaService reglaAsistenciaService;


    @Transactional
    public MarcacionDTO create(MarcacionRequest request) {
        validarRequest(request);

        Empleado empleado = empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new MarcacionBusinessException("Empleado no encontrado"));


        List<Marcacion> delDia = repository.findByEmpleadoIdAndFecha(request.idEmpleado(), request.fecha());

        validarCoherencia(delDia, request);

        Marcacion marcacion = mapper.toEntity(request);
        marcacion.setEmpleado(empleado);

        return mapper.toDTO(repository.save(marcacion));
    }





    @Transactional
    public MarcacionDTO update(Long id, MarcacionRequest request) {
        Marcacion existente = repository.findById(id)
                .orElseThrow(() -> new MarcacionBusinessException("Marcación no encontrada"));

        validarRequest(request);

        existente.setFecha(request.fecha());
        existente.setHora(request.hora());
        existente.setTipo(TipoMarcacion.valueOf(request.tipo()));
        existente.setOrigen(OrigenMarcacion.valueOf(request.origen()));

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new MarcacionBusinessException("Marcación no encontrada para eliminar");
        }
        repository.deleteById(id);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public MarcacionDTO findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new MarcacionBusinessException("Marcación no encontrada"));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<MarcacionDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }


    @Transactional(Transactional.TxType.SUPPORTS)
    public List<MarcacionDTO> findByEmpleadoAndFecha(Long idEmpleado, LocalDate fecha ) {
        return repository.findByEmpleadoIdAndFecha(idEmpleado, fecha).stream()
                .map(mapper::toDTO).toList();
    }

    /**
     * Buscar marcaciones por empleado y rango de fechas
     */
    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<MarcacionDTO> findByEmpleadoAndRango(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByEmpleadoIdAndFechaBetween(idEmpleado, desde, hasta, pageable)
                .map(mapper::toDTO);
    }

    /**
     * Calcular horas trabajadas de un empleado en un día
     */
    @Transactional(Transactional.TxType.SUPPORTS)
    public long calcularHorasTrabajadas(Long idEmpleado, LocalDate fecha) {
        List<Marcacion> delDia = repository.findByEmpleadoIdAndFecha(idEmpleado, fecha);

        if (delDia.isEmpty()) return 0;

        Marcacion primeraEntrada = delDia.stream()
                .filter(m -> m.getTipo() == TipoMarcacion.ENTRADA)
                .findFirst()
                .orElse(null);

        Marcacion ultimaSalida = delDia.stream()
                .filter(m -> m.getTipo() == TipoMarcacion.SALIDA)
                .reduce((first, second) -> second)
                .orElse(null);

        if (primeraEntrada == null || ultimaSalida == null) {
            return 0; // jornada incompleta
        }

        return Duration.between(primeraEntrada.getHora(), ultimaSalida.getHora()).toHours();
    }
    @Transactional(Transactional.TxType.SUPPORTS)
    public ResultadoAsistencia evaluarAsistenciaMarcacion(Marcacion marcacion, LocalTime horaEsperada, Long idRegla) {
        if (marcacion == null || marcacion.getHora() == null) {
            throw new MarcacionBusinessException("Marcación o su hora es nula");
        }
        return reglaAsistenciaService.evaluarAsistencia(idRegla, horaEsperada, marcacion.getHora());
    }

    /**
     * Evalúa la asistencia de un empleado en una fecha, usando la primera marcación de ENTRADA.
     */
    @Transactional(Transactional.TxType.SUPPORTS)
    public ResultadoAsistencia evaluarAsistenciaPorEmpleadoYFecha(EvaluarAsistenciaMarcacionRequest request) {
        List<MarcacionDTO> marcaciones = findByEmpleadoAndFecha(request.idEmpleado(), request.fecha());
        return marcaciones.stream()
            .filter(m -> m.tipo().equalsIgnoreCase(TipoMarcacion.ENTRADA.name()))
            .findFirst()
            .map(mapper::toEntityFromDTO)
            .map(marcacion -> evaluarAsistenciaMarcacion(marcacion, request.horaEsperada(), request.idRegla()))
            .orElseThrow(() -> new MarcacionBusinessException("No se encontró marcación de ENTRADA para el empleado y fecha indicados"));
    }

    private void validarRequest(MarcacionRequest request) {
        if (request.fecha() == null || request.hora() == null) {
            throw new MarcacionBusinessException("Fecha y hora son obligatorias");
        }
        if (request.fecha().isAfter(LocalDate.now())) {
            throw new MarcacionBusinessException("No se permiten marcaciones a futuro");
        }
        try {
            TipoMarcacion.valueOf(request.tipo());
            OrigenMarcacion.valueOf(request.origen());
        } catch (IllegalArgumentException e) {
            throw new MarcacionBusinessException("Tipo u origen inválido");
        }
    }
    private void validarCoherencia(List<Marcacion> delDia, MarcacionRequest request) {
        if (delDia.isEmpty()) {
            if (request.tipo().equals("SALIDA")) {
                throw new MarcacionBusinessException("No se puede registrar SALIDA sin ENTRADA previa");
            }
            return;
        }

        Marcacion ultima = delDia.getLast();

        if (ultima.getTipo().equals(TipoMarcacion.ENTRADA) && request.tipo().equals("ENTRADA")) {
            throw new MarcacionBusinessException("Ya existe una ENTRADA sin SALIDA");
        }
        if (ultima.getTipo().equals(TipoMarcacion.SALIDA) && request.tipo().equals("SALIDA")) {
            throw new MarcacionBusinessException("Ya existe una SALIDA, la siguiente debe ser ENTRADA");
        }
    }
}