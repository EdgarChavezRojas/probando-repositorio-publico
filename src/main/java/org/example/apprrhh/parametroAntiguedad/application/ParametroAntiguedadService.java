package org.example.apprrhh.parametroAntiguedad.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadDTO;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadRequest;
import org.example.apprrhh.parametroAntiguedad.application.mapper.ParametroAntiguedadMapper;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedadRepository;
import org.example.apprrhh.parametroAntiguedad.infrastructure.ParametroAntiguedadException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParametroAntiguedadService {
    private final ParametroAntiguedadRepository repo;
    private final ParametroAntiguedadMapper mapper;

    @Transactional
    public ParametroAntiguedadDTO create(ParametroAntiguedadRequest request) {
        validate(request);
        var entity = mapper.toEntity(request);
        return mapper.toDto(repo.save(entity));
    }

    @Transactional
    public ParametroAntiguedadDTO update(Long id, ParametroAntiguedadRequest request) {
        validate(request);
        var entity = repo.findById(id)
                .orElseThrow(() -> new ParametroAntiguedadException("Parámetro no encontrado"));
        entity.setVigenciaDesde(request.vigenciaDesde());
        entity.setVigenciaHasta(request.vigenciaHasta());
        entity.setAniosDesde(request.aniosDesde());
        entity.setAniosHasta(request.aniosHasta());
        entity.setPorcentaje(request.porcentaje());
        return mapper.toDto(repo.save(entity));
    }

    @Transactional(readOnly = true)
    public Page<ParametroAntiguedadDTO> listAll(Pageable pageable) {
        return repo.findAll(pageable)
                .map(mapper::toDto)
                ;
    }

    @Transactional
    public void delete(Long id) {
        repo.findById(id)
                .orElseThrow(() -> new ParametroAntiguedadException("Parámetro no encontrado"));
        repo.deleteById(id);
    }

    private void validate(ParametroAntiguedadRequest req) {
        if (req.vigenciaHasta().isBefore(req.vigenciaDesde())) {
            throw new ParametroAntiguedadException("La vigencia hasta no puede ser anterior a vigencia desde");
        }
        if (req.aniosHasta() < req.aniosDesde()) {
            throw new ParametroAntiguedadException("El rango de años es inválido");
        }
    }
    @Transactional(readOnly = true)
    public Page<ParametroAntiguedadDTO> findByRangoVigencia(LocalDate inicio, LocalDate fin, Pageable pageable) {
        validarRangoFechas(inicio, fin);
        return repo.findByRangoVigencia(inicio, fin, pageable)

                .map(mapper::toDto)
                ;
    }

    private void validarRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new ParametroAntiguedadException("Las fechas no pueden ser nulas");
        }
        if (fin.isBefore(inicio)) {
            throw new ParametroAntiguedadException("La fecha de fin no puede ser anterior a la de inicio");
        }
    }
}
