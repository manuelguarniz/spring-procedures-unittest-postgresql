package com.example.service.impl;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;
import com.example.repository.CustomClientRepository;
import com.example.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientServiceImpl implements ClientService {

  private final CustomClientRepository customClientRepository;

  @Autowired
  public ClientServiceImpl(CustomClientRepository customClientRepository) {
    this.customClientRepository = customClientRepository;
  }

  @Override
  public ClientWithAccountsDTO getClientWithAccounts(String identifier) {
    if (identifier == null || identifier.trim().isEmpty()) {
      throw new IllegalArgumentException("Client identifier cannot be null or empty");
    }

    try {
      // Get client data using separate procedure
      List<ClientDTO> clients = customClientRepository.getClientData(identifier);

      // Validate that we got exactly one client
      if (clients.isEmpty()) {
        throw new RuntimeException("No client found with identifier: " + identifier);
      }
      if (clients.size() > 1) {
        throw new RuntimeException("Multiple clients found with identifier: " + identifier);
      }

      // Get client accounts using separate procedure
      List<AccountDTO> accounts = customClientRepository.getClientAccounts(identifier);

      // Consolidate data in service layer
      return new ClientWithAccountsDTO(clients.get(0), accounts);

    } catch (Exception e) {
      throw new RuntimeException("Error getting client with accounts for identifier: " + identifier, e);
    }
  }

  @Override
  public ClientDTO getClientData(String identifier) {
    if (identifier == null || identifier.trim().isEmpty()) {
      throw new IllegalArgumentException("Client identifier cannot be null or empty");
    }

    try {
      List<ClientDTO> clients = customClientRepository.getClientData(identifier);

      if (clients.isEmpty()) {
        throw new RuntimeException("No client found with identifier: " + identifier);
      }
      if (clients.size() > 1) {
        throw new RuntimeException("Multiple clients found with identifier: " + identifier);
      }

      return clients.get(0);

    } catch (Exception e) {
      throw new RuntimeException("Error getting client data for identifier: " + identifier, e);
    }
  }

  @Override
  public List<AccountDTO> getClientAccounts(String identifier) {
    if (identifier == null || identifier.trim().isEmpty()) {
      throw new IllegalArgumentException("Client identifier cannot be null or empty");
    }

    try {
      return customClientRepository.getClientAccounts(identifier);

    } catch (Exception e) {
      throw new RuntimeException("Error getting client accounts for identifier: " + identifier, e);
    }
  }
}
