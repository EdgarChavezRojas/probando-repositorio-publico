package org.example.apprrhh.jornadaDiaria.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.jornadaDiaria.application.dto.CalculoJornadaResult;
import org.example.apprrhh.jornadaDiaria.application.dto.JornadaDiariaDTO;
import org.example.apprrhh.jornadaDiaria.application.mapper.JornadaDiariaMapper;
import org.example.apprrhh.jornadaDiaria.domain.EstadoJornada;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiaria;
import org.example.apprrhh.jornadaDiaria.domain.JornadaDiariaRepository;
import org.example.apprrhh.jornadaDiaria.infrastructure.JornadaDiariaBusinessException;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.MarcacionRepository;
import org.example.apprrhh.notificacion.application.event.JornadaEstadoEvent;
import org.example.apprrhh.reglaAsistencia.application.ReglaAsistenciaService;
import org.example.apprrhh.reglasHorasExtra.application.ReglaHorasExtraService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;


@Service
@RequiredArgsConstructor
public class JornadaDiariaService {

    private final JornadaDiariaRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final MarcacionRepository marcacionRepository;
    private final JornadaDiariaMapper mapper;
    private final ApplicationEventPublisher publisher;
    private final ReglaAsistenciaService reglaAsistenciaService;
    private final ReglaHorasExtraService reglaHorasExtraService;



    @Transactional
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new JornadaDiariaBusinessException("Jornada no encontrada");
        }
        repository.deleteById(id);
    }

    @Transactional
    public JornadaDiariaDTO calcularDesdeMarcaciones(Long idEmpleado, LocalDate fecha, Long idReglaAsistencia, Long idReglaHoraExtra) {
        var empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new JornadaDiariaBusinessException("Empleado no encontrado"));
        var valores = calcularValoresJornada(idEmpleado, fecha, idReglaAsistencia, idReglaHoraExtra);
        JornadaDiaria entity = JornadaDiaria.builder()
                .empleado(empleado)
                .fecha(fecha)
                .minTrabajados(valores.minTrabajados())
                .minTarde(valores.minTarde())
                .minHextra(valores.minHextra())
                .estado(EstadoJornada.CALCULADA)
                .observacion("Generada automáticamente desde marcaciones")
                .build();
        entity = repository.save(entity);
        publisher.publishEvent(new JornadaEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdJornada(),
                entity.getEstado(),
                entity.getFecha().toString()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional
    public JornadaDiariaDTO ajustar(Long id, Long idReglaAsistencia, Long idReglaHoraExtra, String observacion) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new JornadaDiariaBusinessException("Jornada no encontrada"));
        var empleado = entity.getEmpleado();
        var fecha = entity.getFecha();
        var valores = calcularValoresJornada(empleado.getIdEmpleado(), fecha, idReglaAsistencia, idReglaHoraExtra);
        entity.setMinTrabajados(valores.minTrabajados());
        entity.setMinTarde(valores.minTarde());
        entity.setMinHextra(valores.minHextra());
        entity.setEstado(EstadoJornada.AJUSTADA);
        entity.setObservacion(observacion);
        entity = repository.save(entity);
        publisher.publishEvent(new JornadaEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdJornada(),
                entity.getEstado(),
                entity.getFecha().toString()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public JornadaDiariaDTO findById(Long id) {
        return repository.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new JornadaDiariaBusinessException("Jornada no encontrada"));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JornadaDiariaDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<JornadaDiariaDTO> findByEmpleadoAndRango(Long idEmpleado, LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByEmpleadoIdAndFechaBetween(idEmpleado, desde, hasta, pageable)
                .map(mapper::toDTO);
    }

    private CalculoJornadaResult calcularValoresJornada(Long idEmpleado, LocalDate fecha, Long idReglaAsistencia, Long idReglaHoraExtra) {
        var marcaciones = marcacionRepository.findByEmpleadoIdAndFecha(idEmpleado, fecha);
        if (marcaciones.isEmpty()) {
            throw new JornadaDiariaBusinessException("No hay marcaciones para ese día");
        }
        long minutosTrabajados = 0;
        marcaciones.sort(Comparator.comparing(Marcacion::getHora));
        for (int i = 0; i < marcaciones.size() - 1; i += 2) {
            minutosTrabajados += java.time.Duration.between(
                    marcaciones.get(i).getHora(),
                    marcaciones.get(i + 1).getHora()
            ).toMinutes();
        }
        int minTarde = 0;
        java.time.LocalTime horaEsperada = java.time.LocalTime.of(8, 0);
        if (!marcaciones.isEmpty()) {
            java.time.LocalTime horaMarcacion = marcaciones.getFirst().getHora();
            minTarde = reglaAsistenciaService.calcularMinutosTardanza(idReglaAsistencia, horaEsperada, horaMarcacion);
        }
        int minHextra = reglaHorasExtraService.obtenerMinutosExtra((int) minutosTrabajados, idReglaHoraExtra);
        return new CalculoJornadaResult((int) minutosTrabajados, minTarde, minHextra);
    }
}
