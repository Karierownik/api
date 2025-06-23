package pl.lodz.p.it.ssbd2025.ssbd01.dto;

import java.util.List;

public record PageDTOWithLinks <T>(
        List<T> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean last,
        String previousPage,
        String nextPage
) {
}