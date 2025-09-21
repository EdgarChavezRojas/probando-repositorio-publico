package org.example.apprrhh.chatbotLog.application.mapper;

import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogDTO;
import org.example.apprrhh.chatbotLog.application.dto.ChatbotLogRequest;
import org.example.apprrhh.chatbotLog.domain.ChatbotLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ChatbotLogMapper {

    @Mapping(target = "idUsuario", source = "usuario.idUsuario")
    ChatbotLogDTO toDTO(ChatbotLog entity);

    @Mapping(target = "idChat", ignore = true)
    @Mapping(target = "usuario.idUsuario", source = "idUsuario")
    @Mapping(target = "ts", expression = "java(LocalDateTime.now())")
    ChatbotLog toEntity(ChatbotLogRequest request);
}