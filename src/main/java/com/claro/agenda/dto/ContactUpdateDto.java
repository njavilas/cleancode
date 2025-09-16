package com.claro.agenda.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactUpdateDto {
    
    @NotNull(message = "ID is required")
    @Valid
    private ContactIdDto id;
    
    @NotNull(message = "Contact data is required")
    @Valid
    private ContactRequestDto contactData;
}
