package org.example.apprrhh.capacitacion.application.mapper;

import org.example.apprrhh.capacitacion.application.dto.CapacitacionDTO;
import org.example.apprrhh.capacitacion.application.dto.CapacitacionRequest;
import org.example.apprrhh.capacitacion.domain.Capacitacion;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.capacitacion.infrastructure.CapacitacionException;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class CapacitacionMapper {

    protected EmpleadoRepository empleadoRepository;
    protected CursoRepository cursoRepository;

    @Autowired
    public void setEmpleadoRepository(EmpleadoRepository empleadoRepository) {
        this.empleadoRepository = empleadoRepository;
    }

    @Autowired
    public void setCursoRepository(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Mapping(target = "idEmpleado", source = "empleado.idEmpleado")
    @Mapping(target = "nroDocEmpleado", source = "empleado.nroDoc")
    @Mapping(target = "idCurso", source = "curso.idCurso")
    @Mapping(target = "tituloCurso", source = "curso.titulo")
    public abstract CapacitacionDTO toDTO(Capacitacion entity);

    @Mapping(target = "idCapacitacion", ignore = true)
    @Mapping(target = "empleado", source = "idEmpleado", qualifiedByName = "resolveEmpleado")
    @Mapping(target = "curso", source = "idCurso", qualifiedByName = "resolveCurso")
    @Mapping(target = "fecha", source = "fecha")
    @Mapping(target = "resultado", source = "resultado", qualifiedByName = "parseResultado")
    @Mapping(target = "certificado", source = "certificado")
    public abstract Capacitacion toEntity(CapacitacionRequest request);

    @Named("resolveEmpleado")
    protected Empleado resolveEmpleado(Long idEmpleado) {
        if (idEmpleado == null) {
            return null;
        }
        return empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new CapacitacionException("Empleado no encontrado con ID: " + idEmpleado));
    }

    @Named("resolveCurso")
    protected Curso resolveCurso(Long idCurso) {
        if (idCurso == null) {
            return null;
        }
        return cursoRepository.findById(idCurso)
                .orElseThrow(() -> new CapacitacionException("Curso no encontrado con ID: " + idCurso));
    }

    @Named("parseResultado")
    protected Double parseResultado(String resultado) {
        if (resultado == null || resultado.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(resultado);
        } catch (NumberFormatException e) {
            throw new CapacitacionException("El resultado debe ser un número válido: " + resultado);
        }
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "empleado", source = "idEmpleado", qualifiedByName = "resolveEmpleado")
    @Mapping(target = "curso", source = "idCurso", qualifiedByName = "resolveCurso")
    @Mapping(target = "fecha", source = "fecha")
    @Mapping(target = "resultado", source = "resultado", qualifiedByName = "parseResultado")
    @Mapping(target = "certificado", source = "certificado")
    public abstract void updateFromRequest(CapacitacionRequest request, @MappingTarget Capacitacion entity);
}
