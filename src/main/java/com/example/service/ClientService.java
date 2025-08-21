package com.example.service;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;

import java.util.List;

public interface ClientService {

  /**
   * Get client with accounts using stored procedures
   * 
   * @param identifier the client identifier
   * @return ClientWithAccountsDTO containing client and accounts data
   */
  ClientWithAccountsDTO getClientWithAccounts(String identifier);

  /**
   * Get only client data using stored procedure
   * 
   * @param identifier the client identifier
   * @return ClientDTO containing client data
   */
  ClientDTO getClientData(String identifier);

  /**
   * Get only client accounts using stored procedure
   * 
   * @param identifier the client identifier
   * @return List of AccountDTO containing accounts data
   */
  List<AccountDTO> getClientAccounts(String identifier);
}
