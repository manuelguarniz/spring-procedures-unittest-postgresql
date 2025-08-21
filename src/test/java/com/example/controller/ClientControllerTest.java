package com.example.controller;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;
import com.example.service.ClientService;
import com.example.util.TestDataLoader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@DisplayName("Client Controller Tests")
class ClientControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ClientService clientService;

  @BeforeEach
  void setUp() {
    // Setup method for potential future use
  }

  @Test
  @DisplayName("Should return client with accounts successfully")
  void getClientWithAccounts_ShouldReturnClientWithAccounts_WhenValidIdentifier() throws Exception {
    // Given
    String identifier = "CLI001";
    ClientWithAccountsDTO expectedResponse = TestDataLoader.getClientWithAccountsByIdentifier(identifier);

    given(clientService.getClientWithAccounts(identifier)).willReturn(expectedResponse);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts", identifier)
        .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.client").exists())
        .andExpect(jsonPath("$.client.id", is(expectedResponse.getClient().getId())))
        .andExpect(jsonPath("$.client.name", is(expectedResponse.getClient().getName())))
        .andExpect(jsonPath("$.client.identifier", is(expectedResponse.getClient().getIdentifier())))
        .andExpect(jsonPath("$.client.email", is(expectedResponse.getClient().getEmail())))
        .andExpect(jsonPath("$.accounts").isArray())
        .andExpect(jsonPath("$.accounts", hasSize(expectedResponse.getAccounts().size())));

    verify(clientService).getClientWithAccounts(identifier);
  }

  @ParameterizedTest
  @ValueSource(strings = { "CLI001", "CLI002", "CLI003" })
  @DisplayName("Should return client with accounts for multiple identifiers")
  void getClientWithAccounts_ShouldReturnCorrectData_ForMultipleIdentifiers(String identifier) throws Exception {
    // Given
    ClientWithAccountsDTO expectedResponse = TestDataLoader.getClientWithAccountsByIdentifier(identifier);

    given(clientService.getClientWithAccounts(identifier)).willReturn(expectedResponse);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts", identifier)
        .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.client.identifier", is(identifier)));

    verify(clientService).getClientWithAccounts(identifier);
  }

  @Test
  @DisplayName("Should return bad request when service throws IllegalArgumentException")
  void getClientWithAccounts_ShouldReturnBadRequest_WhenInvalidIdentifier() throws Exception {
    // Given
    String identifier = "invalid_id";
    given(clientService.getClientWithAccounts(identifier))
        .willThrow(new IllegalArgumentException("Client identifier cannot be null or empty"));

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts", identifier))
        .andExpect(status().isBadRequest());

    verify(clientService).getClientWithAccounts(identifier);
  }

  @Test
  @DisplayName("Should return not found when client does not exist")
  void getClientWithAccounts_ShouldReturnNotFound_WhenClientNotExists() throws Exception {
    // Given
    String identifier = "INVALID_ID";
    given(clientService.getClientWithAccounts(identifier))
        .willThrow(new RuntimeException("No client found with identifier: " + identifier));

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts", identifier))
        .andExpect(status().isNotFound());

    verify(clientService).getClientWithAccounts(identifier);
  }

  @Test
  @DisplayName("Should return client data only successfully")
  void getClientData_ShouldReturnClientData_WhenValidIdentifier() throws Exception {
    // Given
    String identifier = "CLI001";
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    given(clientService.getClientData(identifier)).willReturn(expectedClient);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}", identifier)
        .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(expectedClient.getId())))
        .andExpect(jsonPath("$.name", is(expectedClient.getName())))
        .andExpect(jsonPath("$.identifier", is(expectedClient.getIdentifier())))
        .andExpect(jsonPath("$.email", is(expectedClient.getEmail())));

    verify(clientService).getClientData(identifier);
  }

  @ParameterizedTest
  @CsvSource({
      "CLI001, Juan Pérez",
      "CLI002, María García",
      "CLI003, Carlos López"
  })
  @DisplayName("Should return correct client data for each identifier")
  void getClientData_ShouldReturnCorrectClient_ForEachIdentifier(String identifier, String expectedName)
      throws Exception {
    // Given
    ClientDTO expectedClient = TestDataLoader.getClientByIdentifier(identifier);

    given(clientService.getClientData(identifier)).willReturn(expectedClient);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}", identifier))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name", is(expectedName)))
        .andExpect(jsonPath("$.identifier", is(identifier)));

    verify(clientService).getClientData(identifier);
  }

  @Test
  @DisplayName("Should return client accounts only successfully")
  void getClientAccounts_ShouldReturnAccountData_WhenValidIdentifier() throws Exception {
    // Given
    String identifier = "CLI001";
    ClientDTO client = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(client.getId());

    given(clientService.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts-only", identifier)
        .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$", hasSize(expectedAccounts.size())));

    verify(clientService).getClientAccounts(identifier);
  }

  @ParameterizedTest
  @CsvSource({
      "CLI001, 2", // Cliente 1 tiene 2 cuentas
      "CLI002, 1", // Cliente 2 tiene 1 cuenta
      "CLI003, 1" // Cliente 3 tiene 1 cuenta
  })
  @DisplayName("Should return correct number of accounts for each client")
  void getClientAccounts_ShouldReturnCorrectAccountCount(String identifier, int expectedCount) throws Exception {
    // Given
    ClientDTO client = TestDataLoader.getClientByIdentifier(identifier);
    List<AccountDTO> expectedAccounts = TestDataLoader.getAccountsByClientId(client.getId());

    given(clientService.getClientAccounts(identifier)).willReturn(expectedAccounts);

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts-only", identifier))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(expectedCount)));

    verify(clientService).getClientAccounts(identifier);
  }

  @Test
  @DisplayName("Should return health check successfully")
  void health_ShouldReturnHealthMessage() throws Exception {
    // When & Then
    mockMvc.perform(get("/api/clients/health"))
        .andExpect(status().isOk())
        .andExpect(content().string("Client Controller is running"));

    verify(clientService, never()).getClientWithAccounts(anyString());
    verify(clientService, never()).getClientData(anyString());
    verify(clientService, never()).getClientAccounts(anyString());
  }

  @Test
  @DisplayName("Should handle service exceptions correctly")
  void getClientWithAccounts_ShouldHandleServiceException() throws Exception {
    // Given
    String identifier = "CLI001";
    given(clientService.getClientWithAccounts(identifier))
        .willThrow(new RuntimeException("Service error"));

    // When & Then
    mockMvc.perform(get("/api/clients/{identifier}/accounts", identifier))
        .andExpect(status().isNotFound());

    verify(clientService).getClientWithAccounts(identifier);
  }
}
