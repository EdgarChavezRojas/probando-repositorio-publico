package org.example.apprrhh.ingresoEmpleado.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoDTO;
import org.example.apprrhh.ingresoEmpleado.application.dto.IngresoEmpleadoRequest;
import org.example.apprrhh.ingresoEmpleado.application.mapper.IngresoEmpleadoMapper;
import org.example.apprrhh.ingresoEmpleado.domain.EstadoIngreso;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleado;
import org.example.apprrhh.ingresoEmpleado.domain.IngresoEmpleadoRepository;
import org.example.apprrhh.ingresoEmpleado.infrastructure.IngresoEmpleadoException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IngresoEmpleadoService {

    private final IngresoEmpleadoRepository repository;
    private final IngresoEmpleadoMapper mapper;
    private final ApplicationEventPublisher publisher;

    private static final String NO_INGRESO_ID = "No existe ingreso con ID %d";
    private static final String SOLO_PENDIENTE_EDITAR = "Solo se puede editar un ingreso en estado PENDIENTE";
    private static final String YA_PROCESADO = "El ingreso ya fue procesado";
    private static final String NO_ELIMINAR_APROBADO = "No se puede eliminar un ingreso APROBADO";
    private static final String IDEMPLEADO_INVALIDO = "idEmpleado inválido";
    private static final String PERIODO_INVALIDO = "periodo inválido (YYYY-MM)";
    private static final String PARAMS_INVALIDOS = "Parámetros inválidos";
    private static final String NO_INGRESO_PARAM = "No existe ingreso para los parámetros indicados";
    private static final String MONTO_NEGATIVO = "El monto no puede ser nulo/negativo";
    private static final String HORAS_NEGATIVAS = "Las horas no pueden ser negativas";
    private static final String DEBE_REGISTRAR = "Debe registrar monto > 0 o cantidadHoras > 0";
    private static final String PERIODO_NO_COINCIDE = "El periodo no coincide con la fecha (esperado %s)";
    private static final String DUPLICADO = "Ya existe un ingreso para (empleado, tipo, periodo).";

    @Transactional
    public IngresoEmpleadoDTO crear(IngresoEmpleadoRequest request) {
        validarRequest(request, null);
        IngresoEmpleado entity = mapper.toEntity(request);
        entity.setEstado(EstadoIngreso.PENDIENTE);
        entity = repository.save(entity);
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.IngresoEmpleadoEstadoEvent(
                entity.getEmpleado().getIdEmpleado(),
                entity.getIdIngreso(),
                entity.getEstado()
        ));
        return mapper.toDTO(entity);
    }

    @Transactional
    public IngresoEmpleadoDTO actualizar(Long id, IngresoEmpleadoRequest request) {
        IngresoEmpleado existente = repository.findById(id)
                .orElseThrow(() -> new IngresoEmpleadoException(NO_INGRESO_ID.formatted(id)));
        if (existente.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException(SOLO_PENDIENTE_EDITAR);
        }
        validarRequest(request, id);
        mapper.updateFromRequest(request, existente);
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public IngresoEmpleadoDTO aprobar(Long idIngreso, Long idUsuario) {
        IngresoEmpleado ingreso = repository.findById(idIngreso)
                .orElseThrow(() -> new IngresoEmpleadoException(NO_INGRESO_ID.formatted(idIngreso)));
        if (ingreso.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException(YA_PROCESADO);
        }
        ingreso.setEstado(EstadoIngreso.APROBADO);
        return getIngresoEmpleadoDTO(idUsuario, ingreso);
    }



    @Transactional
    public IngresoEmpleadoDTO rechazar(Long idIngreso, Long idUsuario) {
        IngresoEmpleado ingreso = repository.findById(idIngreso)
                .orElseThrow(() -> new IngresoEmpleadoException(NO_INGRESO_ID.formatted(idIngreso)));
        if (ingreso.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException(YA_PROCESADO);
        }
        ingreso.setEstado(EstadoIngreso.RECHAZADO);
        return getIngresoEmpleadoDTO(idUsuario, ingreso);
    }

    @Transactional
    public void eliminar(Long id) {
        IngresoEmpleado ingreso = repository.findById(id)
                .orElseThrow(() -> new IngresoEmpleadoException(NO_INGRESO_ID.formatted(id)));
        if (ingreso.getEstado() == EstadoIngreso.APROBADO) {
            throw new IngresoEmpleadoException(NO_ELIMINAR_APROBADO);
        }
        repository.deleteById(id);
    }

    // ---- QUERIES (readOnly) ----
    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<IngresoEmpleadoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<IngresoEmpleadoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        if (idEmpleado == null || idEmpleado <= 0) throw new IngresoEmpleadoException(IDEMPLEADO_INVALIDO);
        return repository.findByEmpleadoId(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<IngresoEmpleadoDTO> listarPorPeriodo(String periodo, Pageable pageable) {
        if (periodo == null || !periodo.matches("^(19|20)\\d{2}-(0[1-9]|1[0-2])$"))
            throw new IngresoEmpleadoException(PERIODO_INVALIDO);
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public IngresoEmpleadoDTO obtenerPorEmpleadoPeriodoTipo(Long idEmpleado, String periodo, Long idTipoIng) {
        if (idEmpleado == null || idEmpleado <= 0 || idTipoIng == null || idTipoIng <= 0)
            throw new IngresoEmpleadoException(PARAMS_INVALIDOS);
        if (periodo == null || !periodo.matches("^(19|20)\\d{2}-(0[1-9]|1[0-2])$"))
            throw new IngresoEmpleadoException(PERIODO_INVALIDO);

        return repository.findByEmpleadoIdAndPeriodoAndTipoIngresoId(idEmpleado, periodo, idTipoIng)
                .map(mapper::toDTO)
                .orElseThrow(() -> new IngresoEmpleadoException(NO_INGRESO_PARAM));
    }

    private void validarRequest(IngresoEmpleadoRequest r, Long idParaActualizar) {
        if ( r.monto().signum() < 0) {
            throw new IngresoEmpleadoException(MONTO_NEGATIVO);
        }
        if (r.cantidadHoras() != null && r.cantidadHoras() < 0) {
            throw new IngresoEmpleadoException(HORAS_NEGATIVAS);
        }

        if ((r.cantidadHoras() == null || r.cantidadHoras() == 0) && r.monto().signum() == 0) {
            throw new IngresoEmpleadoException(DEBE_REGISTRAR);
        }

        String ymFecha = YearMonth.from(r.fecha()).toString(); // e.g. 2025-08
        if (!ymFecha.equals(r.periodo())) {
            throw new IngresoEmpleadoException(PERIODO_NO_COINCIDE.formatted(ymFecha));
        }

        Optional<IngresoEmpleado> dup = repository
                .findByEmpleadoIdAndPeriodoAndTipoIngresoId(r.idEmpleado(), r.periodo(), r.idTipoIng());
        if (dup.isPresent() && (idParaActualizar == null || !dup.get().getIdIngreso().equals(idParaActualizar))) {

            throw new IngresoEmpleadoException(DUPLICADO);
        }
    }
    private IngresoEmpleadoDTO getIngresoEmpleadoDTO(Long idUsuario, IngresoEmpleado ingreso) {
        Usuario u = new Usuario();
        u.setIdUsuario(idUsuario);
        ingreso.setAprobadoPor(u);
        ingreso = repository.save(ingreso);
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.IngresoEmpleadoEstadoEvent(
                ingreso.getEmpleado().getIdEmpleado(),
                ingreso.getIdIngreso(),
                ingreso.getEstado()
        ));
        return mapper.toDTO(ingreso);
    }

}