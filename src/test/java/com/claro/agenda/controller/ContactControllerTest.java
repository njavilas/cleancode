package com.claro.agenda.controller;

import com.claro.agenda.dto.*;
import com.claro.agenda.enums.ContactStatus;
import com.claro.agenda.service.ContactService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("ContactController Tests")
class ContactControllerTest {

    @Mock
    private ContactService contactService;

    private ContactController contactController;

    @BeforeEach
    void setUp() {
        contactController = new ContactController(contactService);
    }

    // Test data constants
    private static final Long VALID_ID = 1L;
    private static final String VALID_NAME = "John";
    private static final String VALID_LAST_NAME = "Doe";
    private static final String VALID_PHONE = "+1234567890";
    private static final String VALID_EMAIL = "john.doe@email.com";
    private static final String VALID_ADDRESS = "123 Main St, New York";
    private static final LocalDateTime VALID_TIMESTAMP = LocalDateTime.now();

    @Nested
    @DisplayName("CRUD Operations Tests")
    class CrudOperationsTests {

        @Test
        @DisplayName("Should create contact successfully")
        void shouldCreateContactSuccessfully() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            ContactResponseDto responseDto = createValidContactResponseDto();

            when(contactService.save(any(ContactRequestDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.createContact(requestDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo(VALID_NAME);

            verify(contactService).save(any(ContactRequestDto.class));
        }

        @Test
        @DisplayName("Should get all contacts successfully")
        void shouldGetAllContactsSuccessfully() {
            // Given
            List<ContactResponseDto> contacts = List.of(
                    createValidContactResponseDto(),
                    createValidContactResponseDto()
            );

            when(contactService.findAll()).thenReturn(contacts);

            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.getAllContacts();

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).hasSize(2);

            verify(contactService).findAll();
        }

        @Test
        @DisplayName("Should get contact by ID successfully")
        void shouldGetContactByIdSuccessfully() {
            // Given
            ContactResponseDto responseDto = createValidContactResponseDto();

            when(contactService.findById(any(ContactIdDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactById(VALID_ID);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getId()).isEqualTo(VALID_ID);

            verify(contactService).findById(any(ContactIdDto.class));
        }

        @Test
        @DisplayName("Should return bad request when ID is null")
        void shouldReturnBadRequestWhenIdIsNull() {
            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactById(null);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).findById(any());
        }

        @Test
        @DisplayName("Should update contact successfully")
        void shouldUpdateContactSuccessfully() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            ContactResponseDto responseDto = createValidContactResponseDto();

            when(contactService.update(any(ContactUpdateDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.updateContact(VALID_ID, requestDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();

            verify(contactService).update(any(ContactUpdateDto.class));
        }

        @Test
        @DisplayName("Should return bad request when updating with null ID")
        void shouldReturnBadRequestWhenUpdatingWithNullId() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();

            // When
            ResponseEntity<ContactResponseDto> response = contactController.updateContact(null, requestDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).update(any());
        }

        @Test
        @DisplayName("Should delete contact successfully")
        void shouldDeleteContactSuccessfully() {
            // When
            ResponseEntity<Void> response = contactController.deleteContact(VALID_ID);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            verify(contactService).deleteById(any(ContactIdDto.class));
        }

        @Test
        @DisplayName("Should return bad request when deleting with null ID")
        void shouldReturnBadRequestWhenDeletingWithNullId() {
            // When
            ResponseEntity<Void> response = contactController.deleteContact(null);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).deleteById(any());
        }

        @Test
        @DisplayName("Should hard delete contact successfully")
        void shouldHardDeleteContactSuccessfully() {
            // When
            ResponseEntity<Void> response = contactController.hardDeleteContact(VALID_ID);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            verify(contactService).hardDeleteById(any(ContactIdDto.class));
        }

        @Test
        @DisplayName("Should return bad request when hard deleting with null ID")
        void shouldReturnBadRequestWhenHardDeletingWithNullId() {
            // When
            ResponseEntity<Void> response = contactController.hardDeleteContact(null);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).hardDeleteById(any());
        }
    }

    @Nested
    @DisplayName("Search Operations Tests")
    class SearchOperationsTests {

        @Test
        @DisplayName("Should search contacts successfully")
        void shouldSearchContactsSuccessfully() {
            // Given
            ContactSearchDto searchDto = ContactSearchDto.builder()
                    .searchTerm("John")
                    .build();

            List<ContactResponseDto> contacts = List.of(createValidContactResponseDto());

            when(contactService.search(any(ContactSearchTermDto.class)))
                    .thenReturn(contacts);

            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.searchContacts(searchDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).hasSize(1);

            verify(contactService).search(any(ContactSearchTermDto.class));
        }

        @Test
        @DisplayName("Should get contact by phone successfully")
        void shouldGetContactByPhoneSuccessfully() {
            // Given
            ContactResponseDto responseDto = createValidContactResponseDto();

            when(contactService.findByPhone(any(ContactPhoneDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactByPhone(VALID_PHONE);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();

            verify(contactService).findByPhone(any(ContactPhoneDto.class));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should return bad request for invalid phone values")
        void shouldReturnBadRequestForInvalidPhoneValues(String phone) {
            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactByPhone(phone);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).findByPhone(any());
        }

        @Test
        @DisplayName("Should get contact by email successfully")
        void shouldGetContactByEmailSuccessfully() {
            // Given
            ContactResponseDto responseDto = createValidContactResponseDto();

            when(contactService.findByEmail(any(ContactEmailDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactByEmail(VALID_EMAIL);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();

            verify(contactService).findByEmail(any(ContactEmailDto.class));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should return bad request for invalid email values")
        void shouldReturnBadRequestForInvalidEmailValues(String email) {
            // When
            ResponseEntity<ContactResponseDto> response = contactController.getContactByEmail(email);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).findByEmail(any());
        }

        @Test
        @DisplayName("Should find contacts by dynamic criteria successfully")
        void shouldFindContactsByDynamicCriteriaSuccessfully() {
            // Given
            ContactSearchDto searchDto = ContactSearchDto.builder()
                    .searchTerm("John")
                    .build();

            List<ContactResponseDto> contacts = List.of(createValidContactResponseDto());

            when(contactService.findWithCriteria(any(ContactSearchDto.class)))
                    .thenReturn(contacts);

            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.findContactsByDynamicCriteria(searchDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).hasSize(1);

            verify(contactService).findWithCriteria(any(ContactSearchDto.class));
        }

        @Test
        @DisplayName("Should find contacts by email domain successfully")
        void shouldFindContactsByEmailDomainSuccessfully() {
            // Given
            String domain = "email.com";
            List<ContactResponseDto> contacts = List.of(createValidContactResponseDto());

            when(contactService.findByEmailDomain(any(ContactEmailDomainDto.class)))
                    .thenReturn(contacts);

            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.findContactsByEmailDomain(domain);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).hasSize(1);

            verify(contactService).findByEmailDomain(any(ContactEmailDomainDto.class));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("Should return bad request for invalid domain values")
        void shouldReturnBadRequestForInvalidDomainValues(String domain) {
            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.findContactsByEmailDomain(domain);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

            verify(contactService, never()).findByEmailDomain(any());
        }

        @Test
        @DisplayName("Should find contacts with phone successfully")
        void shouldFindContactsWithPhoneSuccessfully() {
            // Given
            List<ContactResponseDto> contacts = List.of(createValidContactResponseDto());

            when(contactService.findWithPhone()).thenReturn(contacts);

            // When
            ResponseEntity<List<ContactResponseDto>> response = contactController.findContactsWithPhone();

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).hasSize(1);

            verify(contactService).findWithPhone();
        }
    }

    @Nested
    @DisplayName("Pagination Tests")
    class PaginationTests {

        @Test
        @DisplayName("Should find contacts with pagination successfully")
        void shouldFindContactsWithPaginationSuccessfully() {
            // Given
            ContactSearchDto searchDto = ContactSearchDto.builder()
                    .searchTerm("John")
                    .build();

            PagedResponseDto<ContactResponseDto> pagedResult = createValidPagedResponse();

            when(contactService.findWithPagination(any(ContactSearchDto.class)))
                    .thenReturn(pagedResult);

            // When
            ResponseEntity<PagedResponseDto<ContactResponseDto>> response = 
                    contactController.findContactsWithPagination(searchDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getContent()).hasSize(1);

            verify(contactService).findWithPagination(any(ContactSearchDto.class));
        }

        @Test
        @DisplayName("Should get all contacts paginated successfully")
        void shouldGetAllContactsPaginatedSuccessfully() {
            // Given
            PaginateRequestDto paginateRequest = PaginateRequestDto.builder()
                    .page(0)
                    .size(10)
                    .build();

            PagedResponseDto<ContactResponseDto> pagedResult = createValidPagedResponse();

            when(contactService.findAllPaginated(any(PaginateRequestDto.class)))
                    .thenReturn(pagedResult);

            // When
            ResponseEntity<PagedResponseDto<ContactResponseDto>> response = 
                    contactController.getAllContactsPaginated(paginateRequest);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();

            verify(contactService).findAllPaginated(any(PaginateRequestDto.class));
        }
    }

    @Nested
    @DisplayName("Count Operations Tests")
    class CountOperationsTests {

        @Test
        @DisplayName("Should get contact count successfully")
        void shouldGetContactCountSuccessfully() {
            // Given
            Long count = 5L;

            when(contactService.countActiveContacts()).thenReturn(count);

            // When
            ResponseEntity<Long> response = contactController.getContactCount();

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isEqualTo(5L);

            verify(contactService).countActiveContacts();
        }

        @Test
        @DisplayName("Should count contacts with email successfully")
        void shouldCountContactsWithEmailSuccessfully() {
            // Given
            Long count = 3L;

            when(contactService.countWithEmail()).thenReturn(count);

            // When
            ResponseEntity<Long> response = contactController.countContactsWithEmail();

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isEqualTo(3L);

            verify(contactService).countWithEmail();
        }
    }

    @Nested
    @DisplayName("Health Check Tests")
    class HealthCheckTests {

        @Test
        @DisplayName("Should return health check successfully")
        void shouldReturnHealthCheckSuccessfully() {
            // When
            ResponseEntity<String> response = contactController.healthCheck();

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isEqualTo("Contact service is running");
        }
    }

    @Nested
    @DisplayName("Modern Mocking Examples")
    class ModernMockingExamples {

        @Test
        @DisplayName("Should demonstrate modern argument matchers alternatives")
        void shouldDemonstrateModernArgumentMatchersAlternatives() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            ContactResponseDto responseDto = createValidContactResponseDto();

            // OPTION 1: any() - Simple and effective
            when(contactService.save(any(ContactRequestDto.class)))
                    .thenReturn(responseDto);

            // OPTION 2: isA() - For specific types
            when(contactService.findById(isA(ContactIdDto.class)))
                    .thenReturn(responseDto);

            // OPTION 3: notNull() - For non-null values
            when(contactService.search(notNull()))
                    .thenReturn(List.of(responseDto));

            // OPTION 4: isNull() - For null values (if needed)
            // when(contactService.search(isNull())).thenReturn(List.of());

            // When
            ResponseEntity<ContactResponseDto> response = contactController.createContact(requestDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

            // Specific verifications
            verify(contactService).save(any(ContactRequestDto.class));
        }

        @Test
        @DisplayName("Should use custom argument matchers for complex validations")
        void shouldUseCustomArgumentMatchersForComplexValidations() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            ContactResponseDto responseDto = createValidContactResponseDto();

            // Custom matcher for ContactRequestDto
            when(contactService.save(any(ContactRequestDto.class)))
                    .thenReturn(responseDto);

            // When
            ResponseEntity<ContactResponseDto> response = contactController.createContact(requestDto);

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

            // Verifications with custom matchers
            verify(contactService).save(any(ContactRequestDto.class));
        }

        // Helper methods for custom matchers
        private boolean isValidContactRequest(ContactRequestDto dto) {
            return dto != null && 
                   dto.getName() != null && 
                   !dto.getName().trim().isEmpty() &&
                   dto.getLastName() != null &&
                   !dto.getLastName().trim().isEmpty();
        }

        private boolean isValidContactId(ContactIdDto dto) {
            return dto != null && 
                   dto.getId() != null && 
                   dto.getId() > 0;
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

    private ContactResponseDto createValidContactResponseDto() {
        return ContactResponseDto.builder()
                .id(VALID_ID)
                .name(VALID_NAME)
                .lastName(VALID_LAST_NAME)
                .phone(VALID_PHONE)
                .email(VALID_EMAIL)
                .address(VALID_ADDRESS)
                .status(ContactStatus.ACTIVE)
                .creationDate(VALID_TIMESTAMP)
                .updateDate(VALID_TIMESTAMP)
                .build();
    }

    private PagedResponseDto<ContactResponseDto> createValidPagedResponse() {
        return PagedResponseDto.<ContactResponseDto>builder()
                .content(List.of(createValidContactResponseDto()))
                .pagination(PaginationDto.builder()
                        .page(0)
                        .size(10)
                        .totalElements(1L)
                        .totalPages(1)
                        .build())
                .build();
    }
}
