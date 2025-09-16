package com.claro.agenda.interfaces;

import com.claro.agenda.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Interface for contact management REST controller.
 * Defines all HTTP endpoints for contact operations.
 */
@Validated
public interface ContactControllerInterface {
    
    // ========== BASIC CRUD ENDPOINTS ==========
    
    /**
     * Creates a new contact
     * POST /api/contacts
     */
    ResponseEntity<ContactResponseDto> createContact(@Valid @RequestBody ContactRequestDto requestDto);
    
    /**
     * Gets all active contacts
     * GET /api/contacts
     */
    ResponseEntity<List<ContactResponseDto>> getAllContacts();
    
    /**
     * Gets all active contacts with pagination
     * GET /api/contacts/paginated
     */
    ResponseEntity<PagedResponseDto<ContactResponseDto>> getAllContactsPaginated(@ModelAttribute PaginateRequestDto paginateRequest);
    
    /**
     * Finds a contact by ID
     * GET /api/contacts/{id}
     */
    ResponseEntity<ContactResponseDto> getContactById(@PathVariable Long id);
    
    /**
     * Updates an existing contact
     * PUT /api/contacts/{id}
     */
    ResponseEntity<ContactResponseDto> updateContact(@PathVariable Long id,
            @Valid @RequestBody ContactRequestDto requestDto);
    
    /**
     * Deletes a contact (soft delete)
     * DELETE /api/contacts/{id}
     */
    ResponseEntity<Void> deleteContact(@PathVariable Long id);
    
    /**
     * Permanently deletes a contact (hard delete)
     * DELETE /api/contacts/{id}/hard
     */
    ResponseEntity<Void> hardDeleteContact(@PathVariable Long id);
    
    // ========== SEARCH ENDPOINTS ==========
    
    /**
     * Searches contacts by search term
     * GET /api/contacts/search
     */
    ResponseEntity<List<ContactResponseDto>> searchContacts(@ModelAttribute ContactSearchDto searchDto);
    
    /**
     * Finds a contact by phone number
     * GET /api/contacts/phone/{phone}
     */
    ResponseEntity<ContactResponseDto> getContactByPhone(@PathVariable String phone);
    
    /**
     * Finds a contact by email
     * GET /api/contacts/email/{email}
     */
    ResponseEntity<ContactResponseDto> getContactByEmail(@PathVariable String email);
    
    // ========== ADVANCED QUERY ENDPOINTS ==========
    
    /**
     * Finds contacts with dynamic criteria
     * GET /api/contacts/query/dynamic
     */
    ResponseEntity<List<ContactResponseDto>> findContactsByDynamicCriteria(@ModelAttribute ContactSearchDto searchDto);
    
    /**
     * Finds contacts by email domain
     * GET /api/contacts/query/email-domain/{domain}
     */
    ResponseEntity<List<ContactResponseDto>> findContactsByEmailDomain(@PathVariable String domain);
    
    /**
     * Finds contacts that have phone number
     * GET /api/contacts/query/with-phone
     */
    ResponseEntity<List<ContactResponseDto>> findContactsWithPhone();
    
    /**
     * Finds contacts with pagination and criteria
     * GET /api/contacts/query/paginated
     */
    ResponseEntity<PagedResponseDto<ContactResponseDto>> findContactsWithPagination(@ModelAttribute ContactSearchDto searchDto);
    
    // ========== COUNT ENDPOINTS ==========
    
    /**
     * Gets count of active contacts
     * GET /api/contacts/count
     */
    ResponseEntity<Long> getContactCount();
    
    /**
     * Gets count of contacts with email
     * GET /api/contacts/count/with-email
     */
    ResponseEntity<Long> countContactsWithEmail();
    
    // ========== UTILITY ENDPOINTS ==========
    
    /**
     * Health check endpoint
     * GET /api/contacts/health
     */
    ResponseEntity<String> healthCheck();
}
