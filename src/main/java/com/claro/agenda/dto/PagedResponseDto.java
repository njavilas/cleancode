package com.claro.agenda.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagedResponseDto<T> {
    
    private List<T> content;
    private PaginationDto pagination;
    
    public static <T> PagedResponseDto<T> of(List<T> content, PaginationDto pagination) {
        return PagedResponseDto.<T>builder()
                .content(content)
                .pagination(pagination)
                .build();
    }
}
