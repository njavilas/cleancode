package com.claro.agenda.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactIdDto {
    
    @NotNull(message = "ID is required")
    @Positive(message = "ID must be positive")
    private Long id;
}
