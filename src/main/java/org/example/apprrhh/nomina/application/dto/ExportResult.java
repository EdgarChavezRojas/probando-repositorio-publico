package org.example.apprrhh.nomina.application.dto;

public record ExportResult(String fileName, byte[] bytes, String contentType) {}
