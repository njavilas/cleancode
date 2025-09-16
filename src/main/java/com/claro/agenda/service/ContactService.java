package com.claro.agenda.service;

import com.claro.agenda.dto.*;
import com.claro.agenda.entity.Contact;
import com.claro.agenda.entity.QContact;
import com.claro.agenda.enums.ContactStatus;
import com.claro.agenda.exception.ContactNotFoundException;
import com.claro.agenda.interfaces.ContactServiceInterface;
import com.claro.agenda.exception.ContactNotFoundByEmailException;
import com.claro.agenda.exception.ContactNotFoundByPhoneException;
import com.claro.agenda.mapper.ContactMapper;
import com.claro.agenda.mapper.PaginationMapper;
import com.claro.agenda.repository.ContactRepository;
import com.claro.agenda.repository.ContactRepositoryCustom;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ContactService implements ContactServiceInterface {

    private final ContactRepository repository;

    private final ContactRepositoryCustom repositoryCustom;

    public ContactResponseDto save(ContactRequestDto requestDto) {

        Contact contact = ContactMapper.toEntity(requestDto);

        Contact savedContact = repository.save(contact);

        return ContactMapper.toResponseDto(savedContact);
    }

    @Transactional(readOnly = true)
    public List<ContactResponseDto> findAll() {

        log.debug("Getting all active contacts");

        List<Contact> contacts = repository.findByStatus(ContactStatus.ACTIVE);

        log.debug("Found {} active contacts", contacts.size());

        return ContactMapper.toResponseDtoList(contacts);
    }

    @Transactional(readOnly = true)
    public PagedResponseDto<ContactResponseDto> findAllPaginated(PaginateRequestDto paginateRequest) {

        log.debug("Getting paginated contacts - page: {}, size: {}",
                paginateRequest != null ? paginateRequest.getPage() : 0,
                paginateRequest != null ? paginateRequest.getSize() : 10);

        if (paginateRequest == null) {

            paginateRequest = PaginateRequestDto.builder().build();
        }

        Pageable pageable = PageRequest.of(paginateRequest.getPage(), paginateRequest.getSize());

        Page<Contact> contactPage = repository.findByStatus(ContactStatus.ACTIVE, pageable);

        List<ContactResponseDto> content = contactPage.map(ContactMapper::toResponseDto).getContent();

        PaginationDto paginationDto = PaginationMapper.toDto(contactPage);

        log.debug("Pagination completed - total elements: {}, current page: {}",
                contactPage.getTotalElements(), contactPage.getNumber());

        return PagedResponseDto.of(content, paginationDto);
    }

    @Transactional(readOnly = true)
    public ContactResponseDto findById(ContactIdDto idDto) {

        log.debug("Searching contact by ID: {}", idDto.getId());

        Contact contact = repository.findById(idDto.getId())
                .filter(c -> c.getStatus() == ContactStatus.ACTIVE)
                .orElseThrow(() -> {

                    log.warn("Contact not found with ID: {}", idDto.getId());

                    return new ContactNotFoundException(idDto.getId());
                });

        log.debug("Contact found: {} {}", contact.getName(), contact.getLastName());

        return ContactMapper.toResponseDto(contact);
    }

    public ContactResponseDto update(ContactUpdateDto updateDto) {

        log.info("Updating contact with ID: {}", updateDto.getId().getId());

        Contact existingContact = repository.findById(updateDto.getId().getId())
                .filter(c -> c.getStatus() == ContactStatus.ACTIVE)
                .orElseThrow(() -> {

                    log.warn("Contact not found for update with ID: {}", updateDto.getId().getId());

                    return new ContactNotFoundException(updateDto.getId().getId());
                });

        ContactMapper.updateEntityFromRequest(existingContact, updateDto.getContactData());

        Contact updatedContact = repository.save(existingContact);

        log.info("Contact updated successfully: {} {}", updatedContact.getName(), updatedContact.getLastName());

        return ContactMapper.toResponseDto(updatedContact);
    }

    public void deleteById(ContactIdDto idDto) {

        Contact contact = repository.findById(idDto.getId())
                .filter(c -> c.getStatus() == ContactStatus.ACTIVE)
                .orElseThrow(() -> {

                    log.warn("Contact not found for deletion with ID: {}", idDto.getId());

                    return new ContactNotFoundException(idDto.getId());
                });

        contact.setStatus(ContactStatus.INACTIVE);

        repository.save(contact);
    }

    public void hardDeleteById(ContactIdDto idDto) {

        log.warn("Permanently deleting contact with ID: {}", idDto.getId());

        if (!repository.existsById(idDto.getId())) {

            log.warn("Contact not found for permanent deletion with ID: {}", idDto.getId());

            throw new ContactNotFoundException(idDto.getId());
        }

        repository.deleteById(idDto.getId());

        log.warn("Contact permanently deleted with ID: {}", idDto.getId());
    }

    @Transactional(readOnly = true)
    public List<ContactResponseDto> search(ContactSearchTermDto searchTermDto) {

        List<Contact> contacts = StringUtils.hasText(searchTermDto.getSearchTerm())
                ? repository.findByNameOrLastName(searchTermDto.getSearchTerm(), ContactStatus.ACTIVE)
                : repository.findByStatus(ContactStatus.ACTIVE);

        return ContactMapper.toResponseDtoList(contacts);
    }

    @Transactional(readOnly = true)
    public ContactResponseDto findByPhone(ContactPhoneDto phoneDto) {

        Contact contact = repository.findByPhoneAndStatus(phoneDto.getPhone(), ContactStatus.ACTIVE)
                .orElseThrow(() -> {
                    
                    log.warn("Contact not found by phone: {}", phoneDto.getPhone());

                    return new ContactNotFoundByPhoneException(phoneDto.getPhone());
                });

        return ContactMapper.toResponseDto(contact);
    }

    @Transactional(readOnly = true)
    public ContactResponseDto findByEmail(ContactEmailDto emailDto) {

        Contact contact = repository.findByEmailAndStatus(emailDto.getEmail(), ContactStatus.ACTIVE)
                .orElseThrow(() -> {
                    
                    log.warn("Contact not found by email: {}", emailDto.getEmail());

                    return new ContactNotFoundByEmailException(emailDto.getEmail());
                });

        return ContactMapper.toResponseDto(contact);
    }

    @Transactional(readOnly = true)
    public List<ContactResponseDto> findWithCriteria(ContactSearchDto searchDto) {

        ContactStatus status = searchDto.getStatus() != null ? searchDto.getStatus() : ContactStatus.ACTIVE;

        List<Contact> contacts = repositoryCustom.findContactsWithDynamicQuery(
                searchDto.getName(), searchDto.getLastName(), searchDto.getPhone(),
                searchDto.getEmail(), status);

        return ContactMapper.toResponseDtoList(contacts);
    }

    @Transactional(readOnly = true)
    public List<ContactResponseDto> findByEmailDomain(ContactEmailDomainDto domainDto) {

        QContact contact = QContact.contact;

        Predicate predicate = contact.status.eq(ContactStatus.ACTIVE)
                .and(contact.email.endsWith("@" + domainDto.getDomain()));

        List<Contact> contacts = repositoryCustom.findContactsByMultipleCriteria(predicate);

        return ContactMapper.toResponseDtoList(contacts);
    }

    @Transactional(readOnly = true)
    public List<ContactResponseDto> findWithPhone() {

        QContact contact = QContact.contact;

        Predicate predicate = contact.status.eq(ContactStatus.ACTIVE)
                .and(contact.phone.isNotNull().and(contact.phone.isNotEmpty()));

        List<Contact> contacts = repositoryCustom.findContactsByMultipleCriteria(predicate);

        return ContactMapper.toResponseDtoList(contacts);
    }

    @Transactional(readOnly = true)
    public PagedResponseDto<ContactResponseDto> findWithPagination(ContactSearchDto searchDto) {

        QContact contact = QContact.contact;

        BooleanBuilder builder = new BooleanBuilder(contact.status.eq(ContactStatus.ACTIVE));

        if (StringUtils.hasText(searchDto.getSearchTerm())) {

            builder.and(contact.name.containsIgnoreCase(searchDto.getSearchTerm())
                    .or(contact.lastName.containsIgnoreCase(searchDto.getSearchTerm()))
                    .or(contact.email.containsIgnoreCase(searchDto.getSearchTerm())));
        }

        PaginateRequestDto pagination = searchDto.getPagination();

        if (pagination == null) {

            pagination = PaginateRequestDto.builder().build();
        }

        Pageable pageable = PageRequest.of(pagination.getPage(), pagination.getSize());

        List<Contact> contacts = repositoryCustom.findContactsWithPagination(
                builder, (int) pageable.getOffset(), pageable.getPageSize());

        long total = repositoryCustom.countContactsWithCriteria(builder);

        Page<Contact> contactPage = new PageImpl<>(contacts, pageable, total);

        List<ContactResponseDto> content = contactPage.map(ContactMapper::toResponseDto).getContent();

        PaginationDto paginationDto = PaginationMapper.toDto(contactPage);

        return PagedResponseDto.of(content, paginationDto);
    }

    @Transactional(readOnly = true)
    public long countActiveContacts() {

        return repository.countByStatus(ContactStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public long countWithEmail() {

        QContact contact = QContact.contact;

        Predicate predicate = contact.status.eq(ContactStatus.ACTIVE)
                .and(contact.email.isNotNull().and(contact.email.isNotEmpty()));

        return repositoryCustom.countContactsWithCriteria(predicate);
    }
}
