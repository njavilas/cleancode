package com.claro.agenda.interfaces;

import com.claro.agenda.dto.*;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Main interface for contact management service.
 * Contains all CRUD operations, searches and advanced queries.
 */
@Validated
public interface ContactServiceInterface {
    
    // ========== BASIC CRUD OPERATIONS ==========
    
    /**
     * Saves a new contact
     */
    ContactResponseDto save(@Valid ContactRequestDto requestDto);
    
    /**
     * Gets all active contacts
     */
    List<ContactResponseDto> findAll();
    
    /**
     * Gets all active contacts with pagination
     */
    PagedResponseDto<ContactResponseDto> findAllPaginated(@Valid PaginateRequestDto paginateRequest);
    
    /**
     * Finds a contact by ID
     */
    ContactResponseDto findById(@Valid ContactIdDto idDto);
    
    /**
     * Updates an existing contact
     */
    ContactResponseDto update(@Valid ContactUpdateDto updateDto);
    
    /**
     * Deletes a contact (soft delete)
     */
    void deleteById(@Valid ContactIdDto idDto);
    
    /**
     * Permanently deletes a contact (hard delete)
     */
    void hardDeleteById(@Valid ContactIdDto idDto);
    
    // ========== SEARCH OPERATIONS ==========
    
    /**
     * Searches contacts by search term
     */
    List<ContactResponseDto> search(@Valid ContactSearchTermDto searchTermDto);
    
    /**
     * Finds a contact by phone
     */
    ContactResponseDto findByPhone(@Valid ContactPhoneDto phoneDto);
    
    /**
     * Finds a contact by email
     */
    ContactResponseDto findByEmail(@Valid ContactEmailDto emailDto);
    
    // ========== ADVANCED QUERIES ==========
    
    /**
     * Searches contacts with dynamic criteria
     */
    List<ContactResponseDto> findWithCriteria(@Valid ContactSearchDto searchDto);
    
    /**
     * Searches contacts by email domain
     */
    List<ContactResponseDto> findByEmailDomain(@Valid ContactEmailDomainDto domainDto);
    
    /**
     * Searches contacts that have phone
     */
    List<ContactResponseDto> findWithPhone();
    
    /**
     * Searches contacts with pagination and criteria
     */
    PagedResponseDto<ContactResponseDto> findWithPagination(@Valid ContactSearchDto searchDto);
    
    // ========== COUNT OPERATIONS ==========
    
    /**
     * Counts active contacts
     */
    long countActiveContacts();
    
    /**
     * Counts contacts that have email
     */
    long countWithEmail();
}
