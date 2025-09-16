package com.claro.agenda.mapper;

import com.claro.agenda.dto.ContactRequestDto;
import com.claro.agenda.dto.ContactResponseDto;
import com.claro.agenda.entity.Contact;
import com.claro.agenda.enums.ContactStatus;

import java.util.List;
import java.util.stream.Collectors;

public class ContactMapper {

    private ContactMapper() {
        throw new IllegalStateException("Utility class");
    }
    
    public static Contact toEntity(ContactRequestDto dto) {
        
        return Contact.builder()
                .name(dto.getName())
                .lastName(dto.getLastName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .status(ContactStatus.ACTIVE)
                .build();
    }
    
    public static ContactResponseDto toResponseDto(Contact entity) {
        
        return ContactResponseDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .phone(entity.getPhone())
                .email(entity.getEmail())
                .address(entity.getAddress())
                .status(entity.getStatus())
                .creationDate(entity.getCreationDate())
                .updateDate(entity.getUpdateDate())
                .build();
    }
    
    public static List<ContactResponseDto> toResponseDtoList(List<Contact> entities) {
        
        return entities.stream()
                .map(ContactMapper::toResponseDto)
                .collect(Collectors.toList());
    }
    
    public static void updateEntityFromRequest(Contact entity, ContactRequestDto dto) {
        entity.setName(dto.getName());
        entity.setLastName(dto.getLastName());
        entity.setPhone(dto.getPhone());
        entity.setEmail(dto.getEmail());
        entity.setAddress(dto.getAddress());
    }
}
