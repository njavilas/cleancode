package com.claro.agenda.controller;

import com.claro.agenda.dto.*;
import com.claro.agenda.interfaces.ContactControllerInterface;
import com.claro.agenda.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
public class ContactController implements ContactControllerInterface {

    private final ContactService service;

    @PostMapping
    public ResponseEntity<ContactResponseDto> createContact(@Valid @RequestBody ContactRequestDto requestDto) {
        
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(requestDto));
    }

    @GetMapping
    public ResponseEntity<List<ContactResponseDto>> getAllContacts() {
        
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactResponseDto> getContactById(@PathVariable Long id) {

        if (id == null) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactIdDto contactIdDto = ContactIdDto.builder().id(id).build();

        return ResponseEntity.ok(service.findById(contactIdDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactResponseDto> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactRequestDto requestDto) {

        if (id == null) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactUpdateDto contactUpdateDto = ContactUpdateDto.builder()
                .id(ContactIdDto.builder().id(id).build())
                .contactData(requestDto)
                .build();
                
        return ResponseEntity.ok(service.update(contactUpdateDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {

        if (id == null) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactIdDto contactIdDto = ContactIdDto.builder().id(id).build();
        
        service.deleteById(contactIdDto);
        
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDeleteContact(@PathVariable Long id) {

        if (id == null) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactIdDto contactIdDto = ContactIdDto.builder().id(id).build();
        
        service.hardDeleteById(contactIdDto);
        
        return ResponseEntity.noContent().build();
    }

    // Search Operations
    @GetMapping("/search")
    public ResponseEntity<List<ContactResponseDto>> searchContacts(@ModelAttribute ContactSearchDto searchDto) {

        ContactSearchTermDto searchTermDto = ContactSearchTermDto.builder()
                .searchTerm(searchDto.getSearchTerm())
                .build();
                
        return ResponseEntity.ok(service.search(searchTermDto));
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<ContactResponseDto> getContactByPhone(@PathVariable String phone) {

        if (phone == null || phone.trim().isEmpty()) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactPhoneDto phoneDto = ContactPhoneDto.builder().phone(phone).build();
        
        ContactResponseDto contact = service.findByPhone(phoneDto);
        
        return ResponseEntity.ok(contact);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ContactResponseDto> getContactByEmail(@PathVariable String email) {

        if (email == null || email.trim().isEmpty()) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactEmailDto emailDto = ContactEmailDto.builder().email(email).build();
        
        ContactResponseDto contact = service.findByEmail(emailDto);
        
        return ResponseEntity.ok(contact);
    }

    @GetMapping("/query/dynamic")
    public ResponseEntity<List<ContactResponseDto>> findContactsByDynamicCriteria(
            @ModelAttribute ContactSearchDto searchDto) {

        return ResponseEntity.ok(service.findWithCriteria(searchDto));
    }

    @GetMapping("/query/email-domain/{domain}")
    public ResponseEntity<List<ContactResponseDto>> findContactsByEmailDomain(@PathVariable String domain) {

        if (domain == null || domain.trim().isEmpty()) {
            
            return ResponseEntity.badRequest().build();
        }

        ContactEmailDomainDto domainDto = ContactEmailDomainDto.builder().domain(domain).build();
        
        return ResponseEntity.ok(service.findByEmailDomain(domainDto));
    }

    @GetMapping("/query/with-phone")
    public ResponseEntity<List<ContactResponseDto>> findContactsWithPhone() {

        return ResponseEntity.ok(service.findWithPhone());
    }

    @GetMapping("/query/paginated")
    public ResponseEntity<PagedResponseDto<ContactResponseDto>> findContactsWithPagination(
            @ModelAttribute ContactSearchDto searchDto) {

        return ResponseEntity.ok(service.findWithPagination(searchDto));
    }

    @GetMapping("/paginated")
    public ResponseEntity<PagedResponseDto<ContactResponseDto>> getAllContactsPaginated(
            @ModelAttribute PaginateRequestDto paginateRequest) {

        return ResponseEntity.ok(service.findAllPaginated(paginateRequest));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getContactCount() {

        return ResponseEntity.ok(service.countActiveContacts());
    }

    @GetMapping("/count/with-email")
    public ResponseEntity<Long> countContactsWithEmail() {

        return ResponseEntity.ok(service.countWithEmail());
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {

        return ResponseEntity.ok("Contact service is running");
    }
}
