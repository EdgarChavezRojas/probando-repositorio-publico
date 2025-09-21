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
                .orElseThrow(() -> new IngresoEmpleadoException("No existe ingreso con ID " + id));
        if (existente.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException("Solo se puede editar un ingreso en estado PENDIENTE");
        }
        validarRequest(request, id);
        mapper.updateFromRequest(request, existente);
        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public IngresoEmpleadoDTO aprobar(Long idIngreso, Long idUsuario) {
        IngresoEmpleado ingreso = repository.findById(idIngreso)
                .orElseThrow(() -> new IngresoEmpleadoException("No existe ingreso con ID " + idIngreso));
        if (ingreso.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException("El ingreso ya fue procesado");
        }
        ingreso.setEstado(EstadoIngreso.APROBADO);
        return getIngresoEmpleadoDTO(idUsuario, ingreso);
    }



    @Transactional
    public IngresoEmpleadoDTO rechazar(Long idIngreso, Long idUsuario) {
        IngresoEmpleado ingreso = repository.findById(idIngreso)
                .orElseThrow(() -> new IngresoEmpleadoException("No existe ingreso con ID " + idIngreso));
        if (ingreso.getEstado() != EstadoIngreso.PENDIENTE) {
            throw new IngresoEmpleadoException("El ingreso ya fue procesado");
        }
        ingreso.setEstado(EstadoIngreso.RECHAZADO);
        return getIngresoEmpleadoDTO(idUsuario, ingreso);
    }

    @Transactional
    public void eliminar(Long id) {
        IngresoEmpleado ingreso = repository.findById(id)
                .orElseThrow(() -> new IngresoEmpleadoException("No existe ingreso con ID " + id));
        if (ingreso.getEstado() == EstadoIngreso.APROBADO) {
            throw new IngresoEmpleadoException("No se puede eliminar un ingreso APROBADO");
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
        if (idEmpleado == null || idEmpleado <= 0) throw new IngresoEmpleadoException("idEmpleado inválido");
        return repository.findByEmpleado_IdEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<IngresoEmpleadoDTO> listarPorPeriodo(String periodo, Pageable pageable) {
        if (periodo == null || !periodo.matches("^(19|20)\\d{2}-(0[1-9]|1[0-2])$"))
            throw new IngresoEmpleadoException("periodo inválido (YYYY-MM)");
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public IngresoEmpleadoDTO obtenerPorEmpleadoPeriodoTipo(Long idEmpleado, String periodo, Long idTipoIng) {
        if (idEmpleado == null || idEmpleado <= 0 || idTipoIng == null || idTipoIng <= 0)
            throw new IngresoEmpleadoException("Parámetros inválidos");
        if (periodo == null || !periodo.matches("^(19|20)\\d{2}-(0[1-9]|1[0-2])$"))
            throw new IngresoEmpleadoException("periodo inválido (YYYY-MM)");

        return repository.findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(idEmpleado, periodo, idTipoIng)
                .map(mapper::toDTO)
                .orElseThrow(() -> new IngresoEmpleadoException("No existe ingreso para los parámetros indicados"));
    }

    private void validarRequest(IngresoEmpleadoRequest r, Long idParaActualizar) {
        if (r.monto() == null || r.monto().signum() < 0) {
            throw new IngresoEmpleadoException("El monto no puede ser nulo/negativo");
        }
        if (r.cantidadHoras() != null && r.cantidadHoras() < 0) {
            throw new IngresoEmpleadoException("Las horas no pueden ser negativas");
        }

        if ((r.cantidadHoras() == null || r.cantidadHoras() == 0) && r.monto().signum() == 0) {
            throw new IngresoEmpleadoException("Debe registrar monto > 0 o cantidadHoras > 0");
        }

        String ymFecha = YearMonth.from(r.fecha()).toString(); // e.g. 2025-08
        if (!ymFecha.equals(r.periodo())) {
            throw new IngresoEmpleadoException("El periodo no coincide con la fecha (esperado " + ymFecha + ")");
        }

        Optional<IngresoEmpleado> dup = repository
                .findByEmpleado_IdEmpleadoAndPeriodoAndTipoIngreso_IdTipoIng(r.idEmpleado(), r.periodo(), r.idTipoIng());
        if (dup.isPresent() && (idParaActualizar == null || !dup.get().getIdIngreso().equals(idParaActualizar))) {

            throw new IngresoEmpleadoException("Ya existe un ingreso para (empleado, tipo, periodo).");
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