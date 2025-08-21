package com.example.repository.impl;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.util.TestDataLoader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomClientRepository Implementation Tests")
class CustomClientRepositoryImplTest {

  @Mock
  private EntityManager entityManager;

  @Mock
  private StoredProcedureQuery storedProcedureQuery;

  @InjectMocks
  private CustomClientRepositoryImpl customClientRepository;

  @BeforeEach
  void setUp() {
    // Setup method for potential future use
  }

  @Test
  @DisplayName("Should get client data successfully")
  void getClientData_ShouldReturnClientData_WhenValidIdentifier() {
    // Given
    String identifier = "CLI001";
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    List<Object[]> mockResults = new ArrayList<>();
    mockResults.add(new Object[] {
        expectedClient.getId(),
        expectedClient.getName(),
        expectedClient.getIdentifier(),
        expectedClient.getEmail(),
        Timestamp.valueOf(expectedClient.getCreatedAt())
    });

    given(entityManager.createStoredProcedureQuery("get_client_data")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willReturn(true);
    given(storedProcedureQuery.getResultList()).willReturn(mockResults);

    // When
    List<ClientDTO> result = customClientRepository.getClientData(identifier);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());

    ClientDTO resultClient = result.get(0);
    assertEquals(expectedClient.getId(), resultClient.getId());
    assertEquals(expectedClient.getName(), resultClient.getName());
    assertEquals(expectedClient.getIdentifier(), resultClient.getIdentifier());
    assertEquals(expectedClient.getEmail(), resultClient.getEmail());

    verify(entityManager).createStoredProcedureQuery("get_client_data");
    verify(storedProcedureQuery).execute();
  }

  @ParameterizedTest
  @ValueSource(strings = { "CLI001", "CLI002", "CLI003" })
  @DisplayName("Should get client data for multiple identifiers")
  void getClientData_ShouldReturnClientData_ForMultipleIdentifiers(String identifier) {
    // Given
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    List<Object[]> mockResults = new ArrayList<>();
    mockResults.add(new Object[] {
        expectedClient.getId(),
        expectedClient.getName(),
        expectedClient.getIdentifier(),
        expectedClient.getEmail(),
        Timestamp.valueOf(expectedClient.getCreatedAt())
    });

    given(entityManager.createStoredProcedureQuery("get_client_data")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willReturn(true);
    given(storedProcedureQuery.getResultList()).willReturn(mockResults);

    // When
    List<ClientDTO> result = customClientRepository.getClientData(identifier);

    // Then
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(expectedClient.getIdentifier(), result.get(0).getIdentifier());
  }

  @Test
  @DisplayName("Should throw exception when stored procedure fails")
  void getClientData_ShouldThrowException_WhenStoredProcedureFails() {
    // Given
    String identifier = "CLI001";

    given(entityManager.createStoredProcedureQuery("get_client_data")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willThrow(new RuntimeException("Database error"));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> customClientRepository.getClientData(identifier));

    assertTrue(exception.getMessage().contains("Error executing get_client_data procedure"));
  }

  @Test
  @DisplayName("Should get client accounts successfully")
  void getClientAccounts_ShouldReturnAccountData_WhenValidIdentifier() {
    // Given
    String identifier = "CLI001";
    ClientDTO client = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(client.getId());

    List<Object[]> mockResults = new ArrayList<>();
    for (AccountDTO account : expectedAccounts) {
      mockResults.add(new Object[] {
          account.getId(),
          account.getIdClient(),
          account.getAccountNumber(),
          account.getCurrentAmount(),
          Timestamp.valueOf(account.getCreatedAt())
      });
    }

    given(entityManager.createStoredProcedureQuery("get_client_accounts")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willReturn(true);
    given(storedProcedureQuery.getResultList()).willReturn(mockResults);

    // When
    List<AccountDTO> result = customClientRepository.getClientAccounts(identifier);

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

    verify(entityManager).createStoredProcedureQuery("get_client_accounts");
    verify(storedProcedureQuery).execute();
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

    List<Object[]> mockResults = new ArrayList<>();
    for (AccountDTO account : expectedAccounts) {
      mockResults.add(new Object[] {
          account.getId(),
          account.getIdClient(),
          account.getAccountNumber(),
          account.getCurrentAmount(),
          Timestamp.valueOf(account.getCreatedAt())
      });
    }

    given(entityManager.createStoredProcedureQuery("get_client_accounts")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willReturn(true);
    given(storedProcedureQuery.getResultList()).willReturn(mockResults);

    // When
    List<AccountDTO> result = customClientRepository.getClientAccounts(identifier);

    // Then
    assertNotNull(result);
    assertEquals(expectedCount, result.size());
  }

  @Test
  @DisplayName("Should throw exception when get accounts stored procedure fails")
  void getClientAccounts_ShouldThrowException_WhenStoredProcedureFails() {
    // Given
    String identifier = "CLI001";

    given(entityManager.createStoredProcedureQuery("get_client_accounts")).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
        .willReturn(storedProcedureQuery);
    given(storedProcedureQuery.setParameter(anyString(), any())).willReturn(storedProcedureQuery);
    given(storedProcedureQuery.execute()).willThrow(new RuntimeException("Database error"));

    // When & Then
    RuntimeException exception = assertThrows(RuntimeException.class,
        () -> customClientRepository.getClientAccounts(identifier));

    assertTrue(exception.getMessage().contains("Error executing get_client_accounts procedure"));
  }
}
