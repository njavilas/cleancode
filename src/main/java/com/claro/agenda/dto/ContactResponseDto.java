package com.claro.agenda.dto;

import com.claro.agenda.enums.ContactStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactResponseDto {
    private Long id;
    private String name;
    private String lastName;
    private String phone;
    private String email;
    private String address;
    private ContactStatus status;
    private LocalDateTime creationDate;
    private LocalDateTime updateDate;
}
