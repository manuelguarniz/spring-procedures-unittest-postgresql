package com.example.repository;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;

import java.util.List;

public interface CustomClientRepository {

  /**
   * Get client data using stored procedure
   * 
   * @param identifier the client identifier
   * @return List of ClientDTO (should contain only one client)
   */
  List<ClientDTO> getClientData(String identifier);

  /**
   * Get client accounts using stored procedure
   * 
   * @param identifier the client identifier
   * @return List of AccountDTO
   */
  List<AccountDTO> getClientAccounts(String identifier);
}
