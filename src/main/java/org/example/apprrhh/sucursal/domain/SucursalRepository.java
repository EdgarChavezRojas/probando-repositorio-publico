package org.example.apprrhh.sucursal.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.Optional;

public interface SucursalRepository {
    Sucursal save(Sucursal sucursal);
    Optional<Sucursal> findById(Long id);
    Page<Sucursal> findAll(Pageable pageable);
    void deleteById(Long id);
}
