package com.claro.agenda.dto;

import com.claro.agenda.enums.ContactStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactSearchDto {
    private String name;
    private String lastName;
    private String phone;
    private String email;
    private ContactStatus status;
    private String searchTerm;
    private PaginateRequestDto pagination;
}
