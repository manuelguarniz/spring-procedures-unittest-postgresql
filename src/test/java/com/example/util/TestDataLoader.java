package com.example.util;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

public class TestDataLoader {

  private static final ObjectMapper objectMapper = new ObjectMapper()
      .registerModule(new JavaTimeModule());

  /**
   * Load client test data from JSON file
   * 
   * @return List of ClientDTO
   */
  public static List<ClientDTO> loadClientData() {
    try {
      ClassPathResource resource = new ClassPathResource("test-data/client-data.json");
      return objectMapper.readValue(resource.getInputStream(), new TypeReference<List<ClientDTO>>() {
      });
    } catch (IOException e) {
      throw new RuntimeException("Error loading client test data", e);
    }
  }

  /**
   * Load account test data from JSON file
   * 
   * @return List of AccountDTO
   */
  public static List<AccountDTO> loadAccountData() {
    try {
      ClassPathResource resource = new ClassPathResource("test-data/account-data.json");
      return objectMapper.readValue(resource.getInputStream(), new TypeReference<List<AccountDTO>>() {
      });
    } catch (IOException e) {
      throw new RuntimeException("Error loading account test data", e);
    }
  }

  /**
   * Load client with accounts response test data from JSON file
   * 
   * @return ClientWithAccountsDTO
   */
  public static ClientWithAccountsDTO loadClientWithAccountsResponse() {
    try {
      ClassPathResource resource = new ClassPathResource("test-data/client-with-accounts-response.json");
      return objectMapper.readValue(resource.getInputStream(), ClientWithAccountsDTO.class);
    } catch (IOException e) {
      throw new RuntimeException("Error loading client with accounts test data", e);
    }
  }

  /**
   * Get client by identifier from test data
   * 
   * @param identifier the client identifier
   * @return ClientDTO or null if not found
   */
  public static ClientDTO getClientByIdentifier(String identifier) {
    return loadClientData().stream()
        .filter(client -> client.getIdentifier().equals(identifier))
        .findFirst()
        .orElse(null);
  }

  /**
   * Get accounts by client ID from test data
   * 
   * @param clientId the client ID
   * @return List of AccountDTO
   */
  public static List<AccountDTO> getAccountsByClientId(Integer clientId) {
    return loadAccountData().stream()
        .filter(account -> account.getIdClient().equals(clientId))
        .toList();
  }

  /**
   * Get client with accounts by identifier from test data
   * 
   * @param identifier the client identifier
   * @return ClientWithAccountsDTO or null if not found
   */
  public static ClientWithAccountsDTO getClientWithAccountsByIdentifier(String identifier) {
    ClientDTO client = getClientByIdentifier(identifier);
    if (client == null) {
      return null;
    }

    List<AccountDTO> accounts = getAccountsByClientId(client.getId());
    return new ClientWithAccountsDTO(client, accounts);
  }
}
