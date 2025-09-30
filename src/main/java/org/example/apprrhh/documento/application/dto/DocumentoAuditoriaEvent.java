package org.example.apprrhh.documento.application.dto;


import org.example.apprrhh.documento.domain.Documento;

public record DocumentoAuditoriaEvent(Documento documento, String accion, String estadoAnterior, String estadoActual) {
}
