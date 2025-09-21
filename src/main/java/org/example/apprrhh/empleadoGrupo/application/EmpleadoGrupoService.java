package org.example.apprrhh.empleadoGrupo.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoDTO;
import org.example.apprrhh.empleadoGrupo.application.dto.EmpleadoGrupoRequest;
import org.example.apprrhh.empleadoGrupo.application.mapper.EmpleadoGrupoMapper;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupo;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoId;
import org.example.apprrhh.empleadoGrupo.domain.EmpleadoGrupoRepository;
import org.example.apprrhh.empleadoGrupo.infrastructure.EmpleadoGrupoException;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmpleadoGrupoService {

    private final EmpleadoGrupoRepository repo;
    private final EmpleadoRepository empleadoRepo;
    private final GrupoPlanillaRepository grupoRepo;
    private final EmpleadoGrupoMapper mapper;


    @Transactional
    public EmpleadoGrupoDTO asignar(EmpleadoGrupoRequest request) {
        var empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new EmpleadoGrupoException("Empleado no encontrado"));
        var grupo = grupoRepo.findById(request.idGrupo())
                .orElseThrow(() -> new EmpleadoGrupoException("Grupo de planilla no encontrado"));

        validarFechas(request.vigenteDesde(), request.vigenteHasta());
        validarDuplicados(request.idEmpleado(), request.idGrupo(), request.vigenteDesde(), request.vigenteHasta(), Pageable.unpaged());

        var entity = mapper.toEntity(request);
        entity.setEmpleado(empleado);
        entity.setGrupoPlanilla(grupo);

        return mapper.toDTO(repo.save(entity));
    }

    @Transactional
    public Page<EmpleadoGrupoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repo.findByEmpleadoId(idEmpleado, pageable)
                .map(mapper::toDTO)
                ;
    }

    @Transactional
    public Page<EmpleadoGrupoDTO> listarPorGrupo(Long idGrupo, Pageable pageable) {
        return repo.findByGrupoId(idGrupo, pageable)
                .map(mapper::toDTO);
    }

    @Transactional
    public void eliminar(Long idEmpleado, Long idGrupo) {
        var id = new EmpleadoGrupoId(idEmpleado, idGrupo);
        if (!repo.existsById(id)) {
            throw new EmpleadoGrupoException("Asignación no encontrada");
        }
        repo.deleteById(id);
    }

    @Transactional
    public Page<EmpleadoGrupoDTO> listarTodo(Pageable pageable) {
        return repo.findAll(pageable).map(mapper::toDTO);
    }


    @Transactional
    public EmpleadoGrupoDTO update(Long idEmpleado, Long idGrupo, EmpleadoGrupoRequest request) {
        var id = new EmpleadoGrupoId(idEmpleado, idGrupo);
        var entity = repo.findById(id)
                .orElseThrow(() -> new EmpleadoGrupoException("Asignación no encontrada"));

        validarFechas(request.vigenteDesde(), request.vigenteHasta());

        entity.setVigenteDesde(request.vigenteDesde());
        entity.setVigenteHasta(request.vigenteHasta());
        entity.setEmpleado(empleadoRepo.findById(idEmpleado).orElseThrow(
                () -> new EmpleadoGrupoException("Empleado no encontrado")
        ));
        entity.setGrupoPlanilla(grupoRepo.findById(idGrupo).orElseThrow(
                () -> new EmpleadoGrupoException("Grupo de planilla no encontrado")
        ));
        return mapper.toDTO(repo.save(entity));
    }
    private void validarFechas(LocalDate desde, LocalDate hasta) {
        if (hasta != null && hasta.isBefore(desde)) {
            throw new EmpleadoGrupoException("La fecha de fin no puede ser anterior a la fecha de inicio");
        }
    }

    private void validarDuplicados(Long idEmpleado, Long idGrupo, LocalDate desde, LocalDate hasta, Pageable pageable) {
        var asignaciones = repo.findByEmpleadoId(idEmpleado, pageable).stream()
                .filter(eg -> eg.getGrupoPlanilla().getIdGrupoPlanilla().equals(idGrupo))
                .toList();

        for (EmpleadoGrupo existente : asignaciones) {
            boolean solapan = isSolapan(desde, hasta, existente);

            if (solapan) {
                throw new EmpleadoGrupoException("El periodo se solapa con otra asignación previa");
            }
        }
    }

    private boolean isSolapan(LocalDate desde, LocalDate hasta, EmpleadoGrupo existente) {
        LocalDate inicio = existente.getVigenteDesde();
        LocalDate fin = existente.getVigenteHasta();

        // Caso: asignación indefinida actual
        if (fin == null) {
            throw new EmpleadoGrupoException("Ya existe una asignación vigente de este empleado al grupo");
        }

        // Caso: periodos se solapan
        return (desde.isBefore(fin) || desde.equals(fin))
                && (hasta == null || hasta.isAfter(inicio) || hasta.equals(inicio));
    }


}