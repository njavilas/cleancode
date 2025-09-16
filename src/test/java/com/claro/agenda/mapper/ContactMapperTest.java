package com.claro.agenda.mapper;

import com.claro.agenda.dto.ContactRequestDto;
import com.claro.agenda.dto.ContactResponseDto;
import com.claro.agenda.entity.Contact;
import com.claro.agenda.enums.ContactStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ContactMapper")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
class ContactMapperTest {

    // Test data constants for better maintainability
    private static final String VALID_NAME = "John";
    private static final String VALID_LAST_NAME = "Doe";
    private static final String VALID_PHONE = "+1234567890";
    private static final String VALID_EMAIL = "john.doe@email.com";
    private static final String VALID_ADDRESS = "123 Main St, New York";
    private static final Long VALID_ID = 1L;

    @Nested
    @DisplayName("Entity Mapping")
    class EntityMappingTests {

        // Test data factories for this nested class
        static Stream<Arguments> validContactDataProvider() {
            return Stream.of(
                    Arguments.of("Alice", "Brown", "+1555666777", "alice.brown@email.com", "321 Elm St, Houston"),
                    Arguments.of("Bob", "Johnson", "+1122334455", "bob.johnson@email.com", "789 Pine Rd, Chicago"),
                    Arguments.of("Charlie", "Wilson", "+9988776655", "charlie.wilson@email.com", "456 Oak Ave, Miami"),
                    Arguments.of("Diana", "Davis", "+5544332211", "diana.davis@email.com", "123 Pine St, Seattle")
            );
        }

        static Stream<Arguments> invalidContactDataProvider() {
            return Stream.of(
                    Arguments.of("", "ValidLastName", "+1234567890", "valid@email.com", "Valid Address"),
                    Arguments.of("ValidName", "", "+1234567890", "valid@email.com", "Valid Address"),
                    Arguments.of("ValidName", "ValidLastName", "", "valid@email.com", "Valid Address"),
                    Arguments.of("ValidName", "ValidLastName", "+1234567890", "", "Valid Address"),
                    Arguments.of("ValidName", "ValidLastName", "+1234567890", "valid@email.com", "")
            );
        }

        @Test
        @DisplayName("should map ContactRequestDto to Contact entity with all fields")
        void shouldMapContactRequestDtoToEntityWithAllFields() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity)
                    .isNotNull()
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo("John");
                        assertThat(contact.getLastName()).isEqualTo("Doe");
                        assertThat(contact.getPhone()).isEqualTo("+1234567890");
                        assertThat(contact.getEmail()).isEqualTo("john.doe@email.com");
                        assertThat(contact.getAddress()).isEqualTo("123 Main St, New York");
                        assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(contact.getId()).isNull();
                        assertThat(contact.getCreationDate()).isNull();
                        assertThat(contact.getUpdateDate()).isNull();
                    });
        }

        @Test
        @DisplayName("should always set status to ACTIVE when mapping from request DTO")
        void shouldAlwaysSetStatusToActiveFromRequest() {
            // Given
            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name("Test")
                    .build();

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity.getStatus()).isEqualTo(ContactStatus.ACTIVE);
        }

        @ParameterizedTest
        @MethodSource("validContactDataProvider")
        @DisplayName("should map valid contact data correctly")
        void shouldMapValidContactDataCorrectly(String name, String lastName, String phone, String email, String address) {
            // Given
            ContactRequestDto requestDto = createContactRequestDto(name, lastName, phone, email, address);

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertContactEntity(entity, name, lastName, phone, email, address);
        }

        @ParameterizedTest
        @MethodSource("invalidContactDataProvider")
        @DisplayName("should handle invalid contact data gracefully")
        void shouldHandleInvalidContactDataGracefully(String name, String lastName, String phone, String email, String address) {
            // Given
            ContactRequestDto requestDto = createContactRequestDto(name, lastName, phone, email, address);

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity)
                    .isNotNull()
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo(name);
                        assertThat(contact.getLastName()).isEqualTo(lastName);
                        assertThat(contact.getPhone()).isEqualTo(phone);
                        assertThat(contact.getEmail()).isEqualTo(email);
                        assertThat(contact.getAddress()).isEqualTo(address);
                        assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                    });
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"", " ", "  "})
        @DisplayName("should handle null and empty values in ContactRequestDto")
        void shouldHandleNullAndEmptyValuesInRequestDto(String value) {
            // Given
            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name("John")
                    .lastName(value)
                    .phone(value)
                    .email("john@email.com")
                    .address(value)
                    .build();

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity)
                    .isNotNull()
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo("John");
                        assertThat(contact.getLastName()).isEqualTo(value);
                        assertThat(contact.getPhone()).isEqualTo(value);
                        assertThat(contact.getEmail()).isEqualTo("john@email.com");
                        assertThat(contact.getAddress()).isEqualTo(value);
                        assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                    });
        }

        @Test
        @DisplayName("should perform entity mapping efficiently")
        void shouldPerformEntityMappingEfficiently() {
            // Given
            ContactRequestDto requestDto = createValidContactRequestDto();
            int iterations = 1000;

            // When
            long startTime = System.nanoTime();
            for (int i = 0; i < iterations; i++) {
                ContactMapper.toEntity(requestDto);
            }
            long endTime = System.nanoTime();

            // Then
            long totalTime = endTime - startTime;
            double averageTime = (double) totalTime / iterations;
            
            assertThat(averageTime)
                    .as("Average mapping time should be less than 1000 nanoseconds")
                    .isLessThan(1000);
        }
    }

    @Nested
    @DisplayName("Response DTO Mapping")
    class ResponseDtoMappingTests {

        @Test
        @DisplayName("should map Contact entity to ContactResponseDto with all fields")
        void shouldMapContactEntityToResponseDtoWithAllFields() {
            // Given
            LocalDateTime now = LocalDateTime.now();
            Contact entity = createValidContactEntity(1L, "Jane", "Smith", now);

            // When
            ContactResponseDto responseDto = ContactMapper.toResponseDto(entity);

            // Then
            assertThat(responseDto)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(1L);
                        assertThat(dto.getName()).isEqualTo("Jane");
                        assertThat(dto.getLastName()).isEqualTo("Smith");
                        assertThat(dto.getPhone()).isEqualTo("+1987654321");
                        assertThat(dto.getEmail()).isEqualTo("jane.smith@email.com");
                        assertThat(dto.getAddress()).isEqualTo("456 Oak Ave, Los Angeles");
                        assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(dto.getCreationDate()).isEqualTo(now);
                        assertThat(dto.getUpdateDate()).isEqualTo(now);
                    });
        }

        @ParameterizedTest
        @EnumSource(ContactStatus.class)
        @DisplayName("should preserve all status values when mapping to response DTO")
        void shouldPreserveAllStatusValuesWhenMappingToResponse(ContactStatus status) {
            // Given
            Contact entity = Contact.builder()
                    .id(1L)
                    .name("Test")
                    .status(status)
                    .build();

            // When
            ContactResponseDto responseDto = ContactMapper.toResponseDto(entity);

            // Then
            assertThat(responseDto.getStatus()).isEqualTo(status);
        }

        @Test
        @DisplayName("should handle null values in Contact entity when mapping to response DTO")
        void shouldHandleNullValuesInEntityWhenMappingToResponse() {
            // Given
            Contact entity = Contact.builder()
                    .id(1L)
                    .name("John")
                    .lastName(null)
                    .phone(null)
                    .email("john@email.com")
                    .address(null)
                    .status(ContactStatus.ACTIVE)
                    .creationDate(null)
                    .updateDate(null)
                    .build();

            // When
            ContactResponseDto responseDto = ContactMapper.toResponseDto(entity);

            // Then
            assertThat(responseDto)
                    .isNotNull()
                    .satisfies(dto -> {
                        assertThat(dto.getId()).isEqualTo(1L);
                        assertThat(dto.getName()).isEqualTo("John");
                        assertThat(dto.getLastName()).isNull();
                        assertThat(dto.getPhone()).isNull();
                        assertThat(dto.getEmail()).isEqualTo("john@email.com");
                        assertThat(dto.getAddress()).isNull();
                        assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(dto.getCreationDate()).isNull();
                        assertThat(dto.getUpdateDate()).isNull();
                    });
        }
    }

    @Nested
    @DisplayName("List Mapping")
    class ListMappingTests {

        @Test
        @DisplayName("should map list of Contact entities to list of ContactResponseDto")
        void shouldMapContactListToResponseDtoList() {
            // Given
            LocalDateTime now = LocalDateTime.now();
            List<Contact> entities = List.of(
                    createValidContactEntity(1L, "Alice", "Brown", now),
                    Contact.builder()
                            .id(2L)
                            .name("Bob")
                            .lastName("Johnson")
                            .phone("+1122334455")
                            .email("bob.johnson@email.com")
                            .address("789 Pine Rd, Chicago")
                            .status(ContactStatus.INACTIVE)
                            .creationDate(now)
                            .updateDate(now)
                            .build()
            );

            // When
            List<ContactResponseDto> responseDtos = ContactMapper.toResponseDtoList(entities);

            // Then
            assertThat(responseDtos)
                    .isNotNull()
                    .hasSize(2)
                    .satisfies(dtos -> {
                        assertThat(dtos.get(0))
                                .satisfies(dto -> {
                                    assertThat(dto.getId()).isEqualTo(1L);
                                    assertThat(dto.getName()).isEqualTo("Alice");
                                    assertThat(dto.getLastName()).isEqualTo("Brown");
                                    assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                                });
                        
                        assertThat(dtos.get(1))
                                .satisfies(dto -> {
                                    assertThat(dto.getId()).isEqualTo(2L);
                                    assertThat(dto.getName()).isEqualTo("Bob");
                                    assertThat(dto.getLastName()).isEqualTo("Johnson");
                                    assertThat(dto.getStatus()).isEqualTo(ContactStatus.INACTIVE);
                                });
                    });
        }

        @Test
        @DisplayName("should handle empty list when mapping to response DTO list")
        void shouldHandleEmptyListWhenMappingToResponseDtoList() {
            // Given
            List<Contact> emptyList = List.of();

            // When
            List<ContactResponseDto> responseDtos = ContactMapper.toResponseDtoList(emptyList);

            // Then
            assertThat(responseDtos)
                    .isNotNull()
                    .isEmpty();
        }

        @Test
        @DisplayName("should throw exception when mapping null list to response DTO list")
        void shouldThrowExceptionWhenMappingNullListToResponseDtoList() {
            // Given
            List<Contact> nullList = null;

            // When & Then
            assertThatThrownBy(() -> ContactMapper.toResponseDtoList(nullList))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Entity Update")
    class EntityUpdateTests {

        @Test
        @DisplayName("should update Contact entity from ContactRequestDto with all fields")
        void shouldUpdateEntityFromRequestWithAllFields() {
            // Given
            LocalDateTime now = LocalDateTime.now();
            Contact entity = Contact.builder()
                    .id(1L)
                    .name("Old Name")
                    .lastName("Old LastName")
                    .phone("+1111111111")
                    .email("old@email.com")
                    .address("Old Address")
                    .status(ContactStatus.ACTIVE)
                    .creationDate(now)
                    .updateDate(now)
                    .build();

            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name("New Name")
                    .lastName("New LastName")
                    .phone("+9999999999")
                    .email("new@email.com")
                    .address("New Address")
                    .build();

            // When
            ContactMapper.updateEntityFromRequest(entity, requestDto);

            // Then
            assertThat(entity)
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo("New Name");
                        assertThat(contact.getLastName()).isEqualTo("New LastName");
                        assertThat(contact.getPhone()).isEqualTo("+9999999999");
                        assertThat(contact.getEmail()).isEqualTo("new@email.com");
                        assertThat(contact.getAddress()).isEqualTo("New Address");
                        
                        // These should remain unchanged
                        assertThat(contact.getId()).isEqualTo(1L);
                        assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(contact.getCreationDate()).isEqualTo(now);
                        assertThat(contact.getUpdateDate()).isEqualTo(now);
                    });
        }

        @Test
        @DisplayName("should update all fields from request DTO, including null values")
        void shouldUpdateAllFieldsFromRequestDtoIncludingNullValues() {
            // Given
            LocalDateTime now = LocalDateTime.now();
            Contact entity = Contact.builder()
                    .id(1L)
                    .name("Original Name")
                    .lastName("Original LastName")
                    .phone("+1111111111")
                    .email("original@email.com")
                    .address("Original Address")
                    .status(ContactStatus.ACTIVE)
                    .creationDate(now)
                    .updateDate(now)
                    .build();

            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name("Updated Name")
                    .lastName(null) // This will be set to null
                    .phone(null) // This will be set to null
                    .email("updated@email.com")
                    .address(null) // This will be set to null
                    .build();

            // When
            ContactMapper.updateEntityFromRequest(entity, requestDto);

            // Then
            assertThat(entity)
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo("Updated Name");
                        assertThat(contact.getEmail()).isEqualTo("updated@email.com");
                        
                        // These will be updated to null because the mapper sets all fields
                        assertThat(contact.getLastName()).isNull();
                        assertThat(contact.getPhone()).isNull();
                        assertThat(contact.getAddress()).isNull();
                        
                        // These should remain unchanged
                        assertThat(contact.getId()).isEqualTo(1L);
                        assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(contact.getCreationDate()).isEqualTo(now);
                        assertThat(contact.getUpdateDate()).isEqualTo(now);
                    });
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("should maintain data integrity in complete mapping cycle")
        void shouldMaintainDataIntegrityInCompleteMappingCycle() {
            // Given
            ContactRequestDto originalRequest = createValidContactRequestDto();
            LocalDateTime now = LocalDateTime.now();

            // When - Complete cycle: Request -> Entity -> Response
            Contact entity = ContactMapper.toEntity(originalRequest);
            entity.setId(VALID_ID);
            entity.setCreationDate(now);
            entity.setUpdateDate(now);
            
            ContactResponseDto response = ContactMapper.toResponseDto(entity);

            // Then
            assertThat(response)
                    .satisfies(dto -> {
                        assertThat(dto.getName()).isEqualTo(originalRequest.getName());
                        assertThat(dto.getLastName()).isEqualTo(originalRequest.getLastName());
                        assertThat(dto.getPhone()).isEqualTo(originalRequest.getPhone());
                        assertThat(dto.getEmail()).isEqualTo(originalRequest.getEmail());
                        assertThat(dto.getAddress()).isEqualTo(originalRequest.getAddress());
                        assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                        assertThat(dto.getCreationDate()).isEqualTo(now);
                        assertThat(dto.getUpdateDate()).isEqualTo(now);
                    });
        }

        @Test
        @DisplayName("should handle large dataset mapping efficiently")
        void shouldHandleLargeDatasetMappingEfficiently() {
            // Given
            int datasetSize = 1000;
            List<Contact> entities = Stream.generate(() -> 
                    createContactEntity(VALID_ID, "Test", "User", "+1234567890", 
                                      "test@email.com", "Test Address", ContactStatus.ACTIVE, LocalDateTime.now()))
                    .limit(datasetSize)
                    .toList();

            // When
            long startTime = System.nanoTime();
            List<ContactResponseDto> responses = ContactMapper.toResponseDtoList(entities);
            long endTime = System.nanoTime();

            // Then
            long totalTime = endTime - startTime;
            double averageTime = (double) totalTime / datasetSize;
            
            assertThat(responses)
                    .hasSize(datasetSize)
                    .allSatisfy(dto -> {
                        assertThat(dto.getName()).isEqualTo("Test");
                        assertThat(dto.getLastName()).isEqualTo("User");
                        assertThat(dto.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                    });
            
            assertThat(averageTime)
                    .as("Average mapping time for large dataset should be reasonable")
                    .isLessThan(10000); // 10 microseconds per item
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCasesTests {

        @Test
        @DisplayName("should handle maximum length strings")
        void shouldHandleMaximumLengthStrings() {
            // Given
            String maxLengthString = "A".repeat(255);
            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name(maxLengthString)
                    .lastName(maxLengthString)
                    .phone(maxLengthString)
                    .email(maxLengthString)
                    .address(maxLengthString)
                    .build();

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity)
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo(maxLengthString);
                        assertThat(contact.getLastName()).isEqualTo(maxLengthString);
                        assertThat(contact.getPhone()).isEqualTo(maxLengthString);
                        assertThat(contact.getEmail()).isEqualTo(maxLengthString);
                        assertThat(contact.getAddress()).isEqualTo(maxLengthString);
                    });
        }

        @Test
        @DisplayName("should handle special characters in strings")
        void shouldHandleSpecialCharactersInStrings() {
            // Given
            ContactRequestDto requestDto = ContactRequestDto.builder()
                    .name("José María")
                    .lastName("González-Pérez")
                    .phone("+1-555-123-4567")
                    .email("josé.maría@café.com")
                    .address("Calle 123, #45-67, Bogotá, Colombia")
                    .build();

            // When
            Contact entity = ContactMapper.toEntity(requestDto);

            // Then
            assertThat(entity)
                    .satisfies(contact -> {
                        assertThat(contact.getName()).isEqualTo("José María");
                        assertThat(contact.getLastName()).isEqualTo("González-Pérez");
                        assertThat(contact.getPhone()).isEqualTo("+1-555-123-4567");
                        assertThat(contact.getEmail()).isEqualTo("josé.maría@café.com");
                        assertThat(contact.getAddress()).isEqualTo("Calle 123, #45-67, Bogotá, Colombia");
                    });
        }

        @Test
        @DisplayName("should handle concurrent mapping operations")
        void shouldHandleConcurrentMappingOperations() throws InterruptedException {
            // Given
            int threadCount = 10;
            int operationsPerThread = 100;
            ContactRequestDto requestDto = createValidContactRequestDto();
            Thread[] threads = new Thread[threadCount];
            boolean[] results = new boolean[threadCount];

            // When
            for (int i = 0; i < threadCount; i++) {
                final int threadIndex = i;
                threads[i] = new Thread(() -> {
                    try {
                        for (int j = 0; j < operationsPerThread; j++) {
                            Contact entity = ContactMapper.toEntity(requestDto);
                            ContactResponseDto response = ContactMapper.toResponseDto(entity);
                            assertThat(entity).isNotNull();
                            assertThat(response).isNotNull();
                        }
                        results[threadIndex] = true;
                    } catch (Exception e) {
                        results[threadIndex] = false;
                    }
                });
                threads[i].start();
            }

            // Wait for all threads to complete
            for (Thread thread : threads) {
                thread.join();
            }

            // Then
            for (boolean result : results) {
                assertThat(result)
                        .as("All concurrent operations should succeed")
                        .isTrue();
            }
        }
    }

    // Custom Assertions for better test readability
    private void assertContactEntity(Contact entity, String expectedName, String expectedLastName, 
                                   String expectedPhone, String expectedEmail, String expectedAddress) {
        assertThat(entity)
                .isNotNull()
                .satisfies(contact -> {
                    assertThat(contact.getName()).isEqualTo(expectedName);
                    assertThat(contact.getLastName()).isEqualTo(expectedLastName);
                    assertThat(contact.getPhone()).isEqualTo(expectedPhone);
                    assertThat(contact.getEmail()).isEqualTo(expectedEmail);
                    assertThat(contact.getAddress()).isEqualTo(expectedAddress);
                    assertThat(contact.getStatus()).isEqualTo(ContactStatus.ACTIVE);
                });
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

    private ContactRequestDto createContactRequestDto(String name, String lastName, String phone, 
                                                    String email, String address) {
        return ContactRequestDto.builder()
                .name(name)
                .lastName(lastName)
                .phone(phone)
                .email(email)
                .address(address)
                .build();
    }

    private Contact createValidContactEntity(Long id, String name, String lastName, LocalDateTime timestamp) {
        return Contact.builder()
                .id(id)
                .name(name)
                .lastName(lastName)
                .phone("+1987654321")
                .email("jane.smith@email.com")
                .address("456 Oak Ave, Los Angeles")
                .status(ContactStatus.ACTIVE)
                .creationDate(timestamp)
                .updateDate(timestamp)
                .build();
    }

    private Contact createContactEntity(Long id, String name, String lastName, String phone, 
                                      String email, String address, ContactStatus status, LocalDateTime timestamp) {
        return Contact.builder()
                .id(id)
                .name(name)
                .lastName(lastName)
                .phone(phone)
                .email(email)
                .address(address)
                .status(status)
                .creationDate(timestamp)
                .updateDate(timestamp)
                .build();
    }

}
