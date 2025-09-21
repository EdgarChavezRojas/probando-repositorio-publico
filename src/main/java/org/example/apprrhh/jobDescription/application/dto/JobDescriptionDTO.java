package org.example.apprrhh.jobDescription.application.dto;

import java.time.LocalDate;

public record JobDescriptionDTO(
    Long idJobDescription,
    Long idVacante,
    String texto,
    LocalDate fecha
) {}
