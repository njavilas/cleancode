package com.claro.agenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactSearchTermDto {
    
    @NotBlank(message = "Search term is required")
    @Size(min = 2, max = 100, message = "Search term must be between 2 and 100 characters")
    private String searchTerm;
}
