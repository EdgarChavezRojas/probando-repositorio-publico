package org.example.apprrhh.cv.application.dto;

public record CvSearchHit(
        Long idCv,
        Long idEmbedding,
        double distance,
        String modelo,
        Integer dim,
        CvDTO cv
) {}