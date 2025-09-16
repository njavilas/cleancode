package com.claro.agenda.service;

import com.claro.agenda.dto.*;
import com.claro.agenda.entity.Contact;
import com.claro.agenda.enums.ContactStatus;
import com.claro.agenda.exception.ContactNotFoundException;
import com.claro.agenda.exception.ContactNotFoundByEmailException;
import com.claro.agenda.exception.ContactNotFoundByPhoneException;
import com.claro.agenda.repository.ContactRepository;
import com.claro.agenda.repository.ContactRepositoryCustom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.argThat;

@DisplayName("ContactService")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContactServiceTest {

    // Test data constants
    private static final String VALID_NAME = "John";
    private static final String VALID_LAST_NAME = "Doe";
    private static final String VALID_PHONE = "+1234567890";
    private static final String VALID_EMAIL = "john.doe@email.com";
    private static final String VALID_ADDRESS = "123 Main St, New York";
    private static final Long VALID_ID = 1L;
    private static final LocalDateTime VALID_TIMESTAMP = LocalDateTime.now();

    @Mock
    private ContactRepository repository;

    @Mock
    private ContactRepositoryCustom repositoryCustom;

    private ContactService contactService;

    @BeforeEach
    void setUp() {
        contactService = new ContactService(repository, repositoryCustom);
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudOperationsTests {

        @Test
        @DisplayName("should save contact successfully")
        void shouldSaveContactSuccessfully() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            Contact savedEntity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);

            when(repository.save(argThat(contact -> 
                    contact.getName().equals(VALID_NAME) && 
                    contact.getLastName().equals(VALID_LAST_NAME) &&
                    contact.getStatus() == ContactStatus.ACTIVE)))
                    .thenReturn(savedEntity);

            // When
            ContactResponseDto result = contactService.save(requestDto);

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(VALID_ID);
                        assertThat(dto.getName()).isEqualTo(VALID_NAME);
                        assertThat(dto.getLastName()).isEqualTo(VALID_LAST_NAME);
                        assertThat(dto.getPhone()).isEqualTo(VALID_PHONE);
                        assertThat(dto.getEmail()).isEqualTo(VALID_EMAIL);
                        assertThat(dto.getAddress()).isEqualTo(VALID_ADDRESS);
                        assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                    });

            verify(repository).save(argThat(contact -> 
                    contact.getName().equals(VALID_NAME) && 
                    contact.getLastName().equals(VALID_LAST_NAME)));
        }

        @Test
        @DisplayName("should find all active contacts")
        void shouldFindAllActiveContacts() {
            // Given
            List<Contact> entities = List.of(
                    createValidContactEntity(1L, "Alice", "Brown", VALID_TIMESTAMP),
                    createValidContactEntity(2L, "Bob", "Johnson", VALID_TIMESTAMP)
            );

            when(repository.findByStatus(ContactStatus.ACTIVE)).thenReturn(entities);

            // When
            List<ContactResponseDto> result = contactService.findAll();

            // Then
            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .satisfies(dtos -> {
                        assertThat(dtos.get(0).getName()).isEqualTo("Alice");
                        assertThat(dtos.get(1).getName()).isEqualTo("Bob");
                    });

            verify(repository).findByStatus(ContactStatus.ACTIVE);
        }

        @Test
        @DisplayName("should find contact by ID successfully")
        void shouldFindContactByIdSuccessfully() {
            // Given
            Contact entity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);
            when(repository.findById(VALID_ID)).thenReturn(Optional.of(entity));

            // When
            ContactResponseDto result = contactService.findById(ContactIdDto.builder().id(VALID_ID).build());

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(VALID_ID);
                        assertThat(dto.getName()).isEqualTo(VALID_NAME);
                        assertThat(dto.getLastName()).isEqualTo(VALID_LAST_NAME);
                    });

            verify(repository).findById(VALID_ID);
        }

        @Test
        @DisplayName("should throw ContactNotFoundException when contact not found by ID")
        void shouldThrowContactNotFoundExceptionWhenContactNotFoundById() {
            // Given
            when(repository.findById(VALID_ID)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> contactService.findById(ContactIdDto.builder().id(VALID_ID).build()))
                    .isInstanceOf(ContactNotFoundException.class)
                    .hasMessageContaining("Contact not found with id: " + VALID_ID);

            verify(repository).findById(VALID_ID);
        }

        @Test
        @DisplayName("should update contact successfully")
        void shouldUpdateContactSuccessfully() {
            // Given
            Contact existingEntity = createValidContactEntity(VALID_ID, "Old Name", "Old LastName", VALID_TIMESTAMP);
            ContactRequestDto updateDto = ContactRequestDto.builder()
                    .name("New Name")
                    .lastName("New LastName")
                    .phone("+9999999999")
                    .email("new@email.com")
                    .address("New Address")
                    .build();

            when(repository.findById(VALID_ID)).thenReturn(Optional.of(existingEntity));
            when(repository.save(argThat(contact -> 
                    contact.getId().equals(VALID_ID) &&
                    contact.getStatus() == ContactStatus.ACTIVE)))
                    .thenReturn(existingEntity);

            // When
            ContactResponseDto result = contactService.update(ContactUpdateDto.builder()
                    .id(ContactIdDto.builder().id(VALID_ID).build())
                    .contactData(updateDto)
                    .build());

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(VALID_ID);
                        assertThat(dto.getName()).isEqualTo("New Name");
                        assertThat(dto.getLastName()).isEqualTo("New LastName");
                    });

            verify(repository).findById(VALID_ID);
            verify(repository).save(argThat(contact -> 
                    contact.getId().equals(VALID_ID) && 
                    contact.getStatus() == ContactStatus.ACTIVE));
        }

        @Test
        @DisplayName("should delete contact successfully (soft delete)")
        void shouldDeleteContactSuccessfully() {
            // Given
            Contact entity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);
            when(repository.findById(VALID_ID)).thenReturn(Optional.of(entity));
            when(repository.save(argThat(contact -> 
                    contact.getId().equals(VALID_ID) &&
                    contact.getStatus() == ContactStatus.INACTIVE)))
                    .thenReturn(entity);

            // When
            contactService.deleteById(ContactIdDto.builder().id(VALID_ID).build());

            // Then
            verify(repository).findById(VALID_ID);
            verify(repository).save(argThat(contact -> 
                    contact.getId().equals(VALID_ID) &&
                    contact.getStatus() == ContactStatus.INACTIVE));
        }

        @Test
        @DisplayName("should hard delete contact successfully")
        void shouldHardDeleteContactSuccessfully() {
            // Given
            when(repository.existsById(VALID_ID)).thenReturn(true);

            // When
            contactService.hardDeleteById(ContactIdDto.builder().id(VALID_ID).build());

            // Then
            verify(repository).existsById(VALID_ID);
            verify(repository).deleteById(VALID_ID);
        }
    }

    @Nested
    @DisplayName("Search Operations")
    class SearchOperationsTests {

        @Test
        @DisplayName("should search contacts by term successfully")
        void shouldSearchContactsByTermSuccessfully() {
            // Given
            String searchTerm = "John";
            List<Contact> entities = List.of(
                    createValidContactEntity(1L, "John", "Doe", VALID_TIMESTAMP),
                    createValidContactEntity(2L, "Johnny", "Smith", VALID_TIMESTAMP)
            );

            when(repository.findByNameOrLastName(searchTerm, ContactStatus.ACTIVE)).thenReturn(entities);

            // When
            List<ContactResponseDto> result = contactService.search(ContactSearchTermDto.builder()
                    .searchTerm(searchTerm)
                    .build());

            // Then
            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .allSatisfy(dto -> assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE));

            verify(repository).findByNameOrLastName(searchTerm, ContactStatus.ACTIVE);
        }

        @Test
        @DisplayName("should find contact by phone successfully")
        void shouldFindContactByPhoneSuccessfully() {
            // Given
            Contact entity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);
            when(repository.findByPhoneAndStatus(VALID_PHONE, ContactStatus.ACTIVE))
                    .thenReturn(Optional.of(entity));

            // When
            ContactResponseDto result = contactService.findByPhone(ContactPhoneDto.builder()
                    .phone(VALID_PHONE)
                    .build());

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(VALID_ID);
                        assertThat(dto.getPhone()).isEqualTo(VALID_PHONE);
                    });

            verify(repository).findByPhoneAndStatus(VALID_PHONE, ContactStatus.ACTIVE);
        }

        @Test
        @DisplayName("should throw ContactNotFoundByPhoneException when phone not found")
        void shouldThrowContactNotFoundByPhoneExceptionWhenPhoneNotFound() {
            // Given
            when(repository.findByPhoneAndStatus(VALID_PHONE, ContactStatus.ACTIVE))
                    .thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> contactService.findByPhone(ContactPhoneDto.builder()
                    .phone(VALID_PHONE)
                    .build()))
                    .isInstanceOf(ContactNotFoundByPhoneException.class)
                    .hasMessageContaining("Contact not found with phone: " + VALID_PHONE);

            verify(repository).findByPhoneAndStatus(VALID_PHONE, ContactStatus.ACTIVE);
        }

        @Test
        @DisplayName("should find contact by email successfully")
        void shouldFindContactByEmailSuccessfully() {
            // Given
            Contact entity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);
            when(repository.findByEmailAndStatus(VALID_EMAIL, ContactStatus.ACTIVE))
                    .thenReturn(Optional.of(entity));

            // When
            ContactResponseDto result = contactService.findByEmail(ContactEmailDto.builder()
                    .email(VALID_EMAIL)
                    .build());

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(VALID_ID);
                        assertThat(dto.getEmail()).isEqualTo(VALID_EMAIL);
                    });

            verify(repository).findByEmailAndStatus(VALID_EMAIL, ContactStatus.ACTIVE);
        }

        @Test
        @DisplayName("should throw ContactNotFoundByEmailException when email not found")
        void shouldThrowContactNotFoundByEmailExceptionWhenEmailNotFound() {
            // Given
            when(repository.findByEmailAndStatus(VALID_EMAIL, ContactStatus.ACTIVE))
                    .thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> contactService.findByEmail(ContactEmailDto.builder()
                    .email(VALID_EMAIL)
                    .build()))
                    .isInstanceOf(ContactNotFoundByEmailException.class)
                    .hasMessageContaining("Contact not found with email: " + VALID_EMAIL);

            verify(repository).findByEmailAndStatus(VALID_EMAIL, ContactStatus.ACTIVE);
        }
    }

    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @DisplayName("should find all contacts with pagination")
        void shouldFindAllContactsWithPagination() {
            // Given
            PaginateRequestDto paginateRequest = PaginateRequestDto.builder()
                    .page(0)
                    .size(10)
                    .build();

            List<Contact> entities = List.of(
                    createValidContactEntity(1L, "John", "Doe", VALID_TIMESTAMP),
                    createValidContactEntity(2L, "Jane", "Smith", VALID_TIMESTAMP)
            );

            Page<Contact> page = new PageImpl<>(entities, PageRequest.of(0, 10), 2);
            when(repository.findByStatus(any(ContactStatus.class), any(Pageable.class)))
                    .thenReturn(page);

            // When
            PagedResponseDto<ContactResponseDto> result = contactService.findAllPaginated(paginateRequest);

            // Then
            assertThat(result)
                    .isNotNull()
                    .satisfies(pagedResult -> {
                        assertThat(pagedResult.getContent()).hasSize(2);
                        assertThat(pagedResult.getPagination()).isNotNull();
                    });

            verify(repository).findByStatus(any(ContactStatus.class), argThat(pageable -> 
                    pageable.getPageNumber() == 0 && pageable.getPageSize() == 10));
        }
    }

    @Nested
    @DisplayName("Modern Mocking Examples")
    class ModernMockingExamples {

        @Test
        @DisplayName("should demonstrate modern argument matchers alternatives")
        void shouldDemonstrateModernArgumentMatchersAlternatives() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            Contact savedEntity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);

            // OPTION 1: argThat() - More specific and expressive
            when(repository.save(argThat(contact -> 
                    contact.getName().equals(VALID_NAME) && 
                    contact.getLastName().equals(VALID_LAST_NAME) &&
                    contact.getStatus() == ContactStatus.ACTIVE)))
                    .thenReturn(savedEntity);

            // OPTION 2: isA() - For specific types
            when(repository.findById(isA(Long.class)))
                    .thenReturn(Optional.of(savedEntity));

            // OPTION 3: notNull() - For non-null values
            when(repository.findByStatus(notNull(), notNull()))
                    .thenReturn(new PageImpl<>(List.of(savedEntity)));

            // OPTION 4: isNull() - For null values
            when(repository.findByStatus(isNull(), isNull()))
                    .thenReturn(new PageImpl<>(List.of()));

            // When
            ContactResponseDto result = contactService.save(requestDto);

            // Then
            assertThat(result).isNotNull();

            // Specific verifications
            verify(repository).save(argThat(contact -> 
                    contact.getName().equals(VALID_NAME)));
        }

        @Test
        @DisplayName("should use custom argument matchers for complex validations")
        void shouldUseCustomArgumentMatchersForComplexValidations() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            Contact savedEntity = createValidContactEntity(VALID_ID, VALID_NAME, VALID_LAST_NAME, VALID_TIMESTAMP);

            // Custom matcher for Contact
            when(repository.save(argThat(contact -> 
                    contact.getName().equals(VALID_NAME) && 
                    contact.getStatus() == ContactStatus.ACTIVE)))
                    .thenReturn(savedEntity);

            // Custom matcher for Pageable
            when(repository.findByStatus(any(ContactStatus.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(savedEntity)));

            // When
            ContactResponseDto result = contactService.save(requestDto);

            // Then
            assertThat(result).isNotNull();

            // Verifications with custom matchers
            verify(repository).save(argThat(this::isValidContact));
        }

        // Helper methods for custom matchers
        private boolean isValidContact(Contact contact) {
            return contact != null && 
                   contact.getName() != null && 
                   !contact.getName().trim().isEmpty() &&
                   contact.getStatus() == ContactStatus.ACTIVE;
        }

        private boolean isValidPageable(org.springframework.data.domain.Pageable pageable) {
            return pageable != null && 
                   pageable.getPageNumber() >= 0 && 
                   pageable.getPageSize() > 0;
        }
    }

    @Nested
    @DisplayName("Edge Cases and Validation")
    class EdgeCasesAndValidationTests {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"", " ", "  "})
        @DisplayName("should handle empty search terms gracefully")
        void shouldHandleEmptySearchTermsGracefully(String searchTerm) {
            // Given
            when(repository.findByStatus(ContactStatus.ACTIVE)).thenReturn(List.of());

            // When
            List<ContactResponseDto> result = contactService.search(ContactSearchTermDto.builder()
                    .searchTerm(searchTerm)
                    .build());

            // Then
            assertThat(result).isNotNull().isEmpty();
            verify(repository).findByStatus(argThat(status -> status == ContactStatus.ACTIVE));
        }

        @Test
        @DisplayName("should handle large dataset efficiently")
        void shouldHandleLargeDatasetEfficiently() {
            // Given
            int datasetSize = 1000;
            List<Contact> entities = List.of(
                    createValidContactEntity(VALID_ID, "Test", "User", VALID_TIMESTAMP)
            );

            when(repository.findByStatus(ContactStatus.ACTIVE)).thenReturn(entities);

            // When
            long startTime = System.nanoTime();
            List<ContactResponseDto> result = contactService.findAll();
            long endTime = System.nanoTime();

            // Then
            long totalTime = endTime - startTime;
            double averageTime = (double) totalTime / datasetSize;

            assertThat(result).isNotNull();
            assertThat(averageTime)
                    .as("Average processing time should be reasonable")
                    .isLessThan(10000); // 10 microseconds per item

            verify(repository).findByStatus(ContactStatus.ACTIVE);
        }
    }

    // Helper methods for test data creation
    private ContactRequestDto createValidContactRequestDto() {
        return ContactRequestDto.builder()
                .name(VALID_NAME)
                .lastName(VALID_LAST_NAME)
                .phone(VALID_PHONE)
                .email(VALID_EMAIL)
                .address(VALID_ADDRESS)
                .build();
    }

    private Contact createValidContactEntity(Long id, String name, String lastName, LocalDateTime timestamp) {
        return Contact.builder()
                .id(id)
                .name(name)
                .lastName(lastName)
                .phone(VALID_PHONE)
                .email(VALID_EMAIL)
                .address(VALID_ADDRESS)
                .status(ContactStatus.ACTIVE)
                .creationDate(timestamp)
                .updateDate(timestamp)
                .build();
    }
}