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

@Service
@RequiredArgsConstructor
public class ParametroAntiguedadService {
    private final ParametroAntiguedadRepository repo;
    private final ParametroAntiguedadMapper mapper;



    @Transactional
    public ParametroAntiguedadDTO create(ParametroAntiguedadRequest request) {
        ParametroAntiguedadRequest safeRequest = sanitizeRequest(request);
        validate(safeRequest);
        var entity = mapper.toEntity(safeRequest);
        return mapper.toDto(repo.save(entity));
    }

    @Transactional
    public ParametroAntiguedadDTO update(Long id, ParametroAntiguedadRequest request) {
        ParametroAntiguedadRequest safeRequest = sanitizeRequest(request);
        validate(safeRequest);
        var entity = repo.findById(id)
                .orElseThrow(() -> new ParametroAntiguedadException("Parámetro no encontrado"));
        entity.setVigenciaDesde(safeRequest.vigenciaDesde());
        entity.setVigenciaHasta(safeRequest.vigenciaHasta());
        entity.setAniosDesde(safeRequest.aniosDesde());
        entity.setAniosHasta(safeRequest.aniosHasta());
        entity.setPorcentaje(safeRequest.porcentaje());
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
    private ParametroAntiguedadRequest sanitizeRequest(ParametroAntiguedadRequest req) {
        String safeVigenciaDesde = req.vigenciaDesde() != null ? org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(req.vigenciaDesde().toString()) : null;
        String safeVigenciaHasta = req.vigenciaHasta() != null ? org.example.apprrhh.shared.infrastructure.ValidationUtils.sanitizeXSS(req.vigenciaHasta().toString()) : null;
        LocalDate vigenciaDesde = safeVigenciaDesde != null ? LocalDate.parse(safeVigenciaDesde) : null;
        LocalDate vigenciaHasta = safeVigenciaHasta != null ? LocalDate.parse(safeVigenciaHasta) : null;
        return new ParametroAntiguedadRequest(
                vigenciaDesde,
                vigenciaHasta,
                req.aniosDesde(),
                req.aniosHasta(),
                req.porcentaje()
        );
    }
}
