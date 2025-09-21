package org.example.apprrhh.empleado.adapters.out;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EmpleadoJpaRepository extends JpaRepository<Empleado,Long> {
    Page<Empleado> findByNroDoc(String nroDoc, Pageable pageable) ;
    Page<Empleado> findByEstado(EstadoEmpleado estado, Pageable pageable);
    Page<Empleado> findByDepartamentoNombreContainingIgnoreCase(String nombre, Pageable pageable) ;
    Page<Empleado> findBySucursalNombreContainingIgnoreCase(String nombre, Pageable pageable) ;
    List<Empleado> findByIdEmpleadoIn(Collection<Long> ids) ;
}
