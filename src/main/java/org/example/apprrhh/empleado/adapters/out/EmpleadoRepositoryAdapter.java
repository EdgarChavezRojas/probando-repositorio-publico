package org.example.apprrhh.empleado.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmpleadoRepositoryAdapter implements EmpleadoRepository {
    private final EmpleadoJpaRepository jpa;

    @Override
    public Empleado save(Empleado empleado) {
        return jpa.save(empleado);
    }

    @Override
    public Optional<Empleado> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Empleado> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Page<Empleado> findByEstado(EstadoEmpleado estado, Pageable pageable){ return jpa.findByEstado(estado, pageable); }

    @Override
    public Page<Empleado> findByNroDoc(String nroDoc, Pageable pageable){ return jpa.findByNroDoc(nroDoc, pageable); }

    @Override
    public Page<Empleado> findByDepartamentoNombreContainingIgnoreCase(String nombre, Pageable pageable){ return jpa.findByDepartamentoNombreContainingIgnoreCase(nombre, pageable); }

    @Override
    public Page<Empleado> findBySucursalNombreContainingIgnoreCase(String nombre, Pageable pageable){ return jpa.findBySucursalNombreContainingIgnoreCase(nombre, pageable); }

    @Override
    public List<Empleado> findByIdEmpleadoList(List<Long> ids) {
        return jpa.findByIdEmpleadoIn(ids);
    }


    @Override
    public boolean existsById(Long id) {
        return jpa.existsById(id);
    }

    @Override
    public boolean existsByNroDocAndTipoDoc(String nroDoc, String tipoDoc) {
        return jpa.existsByNroDocAndTipoDoc(nroDoc, tipoDoc);
    }

    @Override
    public Optional<Empleado> findByNroDocAndTipoDoc(String nroDoc, String tipoDoc) {
        return jpa.findByNroDocAndTipoDoc(nroDoc, tipoDoc);
    }
}