package org.example.apprrhh.notificacion.domain;


import java.util.List;
import java.util.Optional;

public interface DeviceTokenRepository {
    DeviceToken save(DeviceToken t);
    List<DeviceToken> findActivosByEmpleado(Long idEmpleado);
    Optional<DeviceToken> findByToken(String token);
    boolean existsByToken(String token);
}