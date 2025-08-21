package com.example.service.impl;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;
import com.example.repository.CustomClientRepository;
import com.example.util.TestDataLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Client Service Implementation Tests")
class ClientServiceImplTest {

  @Mock
  private CustomClientRepository customClientRepository;

  @InjectMocks
  private ClientServiceImpl clientService;

  @BeforeEach
  void setUp() {
    // Setup method for potential future use
  }

  @Test
  @DisplayName("Should get client with accounts successfully")
  void getClientWithAccounts_ShouldReturnClientWithAccounts_WhenValidIdentifier() {
    // Given
    String identifier = "CLI001";
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(expectedClient.getId());

    given(customClientRepository.getClientData(identifier)).willReturn(List.of(expectedClient));
    given(customClientRepository.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When
    ClientWithAccountsDTO result = clientService.getClientWithAccounts(identifier);

    // Then
    assertNotNull(result);
    assertNotNull(result.getClient());
    assertNotNull(result.getAccounts());

    assertEquals(expectedClient.getId(), result.getClient().getId());
    assertEquals(expectedClient.getName(), result.getClient().getName());
    assertEquals(expectedClient.getIdentifier(), result.getClient().getIdentifier());
    assertEquals(expectedClient.getEmail(), result.getClient().getEmail());

    assertEquals(expectedAccounts.size(), result.getAccounts().size());

    verify(customClientRepository).getClientData(identifier);
    verify(customClientRepository).getClientAccounts(identifier);
  }

  @ParameterizedTest
  @ValueSource(strings = { "CLI001", "CLI002", "CLI003" })
  @DisplayName("Should get client with accounts for multiple identifiers")
  void getClientWithAccounts_ShouldReturnCorrectData_ForMultipleIdentifiers(String identifier) {
    // Given
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(expectedClient.getId());

    given(customClientRepository.getClientData(identifier)).willReturn(List.of(expectedClient));
    given(customClientRepository.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When
    ClientWithAccountsDTO result = clientService.getClientWithAccounts(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedClient.getIdentifier(), result.getClient().getIdentifier());
    assertEquals(expectedAccounts.size(), result.getAccounts().size());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = { "   ", "\t", "\n" })
  @DisplayName("Should throw exception for invalid identifiers")
  void getClientWithAccounts_ShouldThrowException_WhenInvalidIdentifier(String identifier) {
    // When & Then
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> clientService.getClientWithAccounts(identifier));

    assertEquals("Client identifier cannot be null or empty", exception.getMessage());

    verify(customClientRepository, never()).getClientData(anyString());
    verify(customClientRepository, never()).getClientAccounts(anyString());
  }

  @Test
  @DisplayName("Should throw exception when client not found")
  void getClientWithAccounts_ShouldThrowException_WhenClientNotFound() {
    // Given
    String identifier = "INVALID_ID";
    given(customClientRepository.getClientData(identifier)).willReturn(new ArrayList<>());

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> clientService.getClientWithAccounts(identifier));

    assertTrue(exception.getMessage().contains("Error getting client with accounts"));

    verify(customClientRepository).getClientData(identifier);
    verify(customClientRepository, never()).getClientAccounts(anyString());
  }

  @Test
  @DisplayName("Should throw exception when multiple clients found")
  void getClientWithAccounts_ShouldThrowException_WhenMultipleClientsFound() {
    // Given
    String identifier = "CLI001";
    ClientDTO client1 = TestDataLoader.getClientByIdentifier("CLI001");
    ClientDTO client2 = TestDataLoader.getClientByIdentifier("CLI002");

    given(customClientRepository.getClientData(identifier)).willReturn(Arrays.asList(client1, client2));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> clientService.getClientWithAccounts(identifier));

    assertTrue(exception.getMessage().contains("Error getting client with accounts"));

    verify(customClientRepository).getClientData(identifier);
    verify(customClientRepository, never()).getClientAccounts(anyString());
  }

  @Test
  @DisplayName("Should get client data only successfully")
  void getClientData_ShouldReturnClientData_WhenValidIdentifier() {
    // Given
    String identifier = "CLI001";
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    given(customClientRepository.getClientData(identifier)).willReturn(List.of(expectedClient));

    // When
    ClientDTO result = clientService.getClientData(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedClient.getId(), result.getId());
    assertEquals(expectedClient.getName(), result.getName());
    assertEquals(expectedClient.getIdentifier(), result.getIdentifier());
    assertEquals(expectedClient.getEmail(), result.getEmail());

    verify(customClientRepository).getClientData(identifier);
  }

  @ParameterizedTest
  @CsvSource({
      "CLI001, Juan Pérez",
      "CLI002, María García",
      "CLI003, Carlos López"
  })
  @DisplayName("Should get correct client data for each identifier")
  void getClientData_ShouldReturnCorrectClient_ForEachIdentifier(String identifier, String expectedName) {
    // Given
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    given(customClientRepository.getClientData(identifier)).willReturn(List.of(expectedClient));

    // When
    ClientDTO result = clientService.getClientData(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedName, result.getName());
    assertEquals(identifier, result.getIdentifier());
  }

  @Test
  @DisplayName("Should get client accounts only successfully")
  void getClientAccounts_ShouldReturnAccountData_WhenValidIdentifier() {
    // Given
    String identifier = "CLI001";
    ClientDTO client = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(client.getId());

    given(customClientRepository.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When
    List<AccountDTO> result = clientService.getClientAccounts(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedAccounts.size(), result.size());

    for (int i = 0; i < expectedAccounts.size(); i++) {
      AccountDTO expected = expectedAccounts.get(i);
      AccountDTO actual = result.get(i);

      assertEquals(expected.getId(), actual.getId());
      assertEquals(expected.getIdClient(), actual.getIdClient());
      assertEquals(expected.getAccountNumber(), actual.getAccountNumber());
      assertEquals(expected.getCurrentAmount(), actual.getCurrentAmount());
    }

    verify(customClientRepository).getClientAccounts(identifier);
  }

  @ParameterizedTest
  @CsvSource({
      "CLI001, 2", // Cliente 1 tiene 2 cuentas
      "CLI002, 1", // Cliente 2 tiene 1 cuenta
      "CLI003, 1" // Cliente 3 tiene 1 cuenta
  })
  @DisplayName("Should return correct number of accounts for each client")
  void getClientAccounts_ShouldReturnCorrectAccountCount(String identifier, int expectedCount) {
    // Given
    ClientDTO client = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(client.getId());

    given(customClientRepository.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When
    List<AccountDTO> result = clientService.getClientAccounts(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedCount, result.size());
  }

  @Test
  @DisplayName("Should handle repository exception correctly")
  void getClientWithAccounts_ShouldThrowException_WhenRepositoryFails() {
    // Given
    String identifier = "CLI001";
    given(customClientRepository.getClientData(identifier))
        .willThrow(new RuntimeException("Repository error"));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> clientService.getClientWithAccounts(identifier));

    assertTrue(exception.getMessage().contains("Error getting client with accounts"));

    verify(customClientRepository).getClientData(identifier);
  }
}
