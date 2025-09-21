package org.example.apprrhh.okr.application.dto;

public record OKRDashboardResumenDTO(String periodo,
                                     Long totalOkrs,
                                     Double cumplimientoPromedio,
                                     Long evaluacionesInvolucradas) {
}
