package com.claro.agenda.mapper;

import com.claro.agenda.dto.PaginationDto;
import org.springframework.data.domain.Page;

public class PaginationMapper {
    
    public static PaginationDto toDto(Page<?> page) {
        if (page == null) {
            return null;
        }
        
        return PaginationDto.builder()
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
    
    public static PaginationDto toDto(int page, int size, long totalElements, int totalPages) {
        return PaginationDto.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 0)
                .last(page == totalPages - 1)
                .hasNext(page < totalPages - 1)
                .hasPrevious(page > 0)
                .build();
    }
}
