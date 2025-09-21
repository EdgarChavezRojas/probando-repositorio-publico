package org.example.apprrhh.shared.application;

import java.util.List;

public record PaginatedResponse<T>(List<T> content, long totalElements, int totalPages, int page, int size) {

}
