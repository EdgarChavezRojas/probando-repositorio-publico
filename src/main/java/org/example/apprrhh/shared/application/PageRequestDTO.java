package org.example.apprrhh.shared.application;

public record PageRequestDTO(int page, int size, String sort) {
//    public void PageRequestDto {
//        if (page < 0) throw new IllegalArgumentException("page >= 0");
//        if (size <= 0 || size > 200) throw new IllegalArgumentException("1 <= size <= 200");
//    }
}
