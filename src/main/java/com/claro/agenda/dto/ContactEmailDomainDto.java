package com.claro.agenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactEmailDomainDto {
    
    @NotBlank(message = "Email domain is required")
    @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9.-]*[a-zA-Z0-9]$", 
             message = "Email domain must be valid")
    private String domain;
}
