package com.example.dto;

import java.util.List;

public class ClientWithAccountsDTO {
  private ClientDTO client;
  private List<AccountDTO> accounts;

  // Constructors
  public ClientWithAccountsDTO() {
  }

  public ClientWithAccountsDTO(ClientDTO client, List<AccountDTO> accounts) {
    this.client = client;
    this.accounts = accounts;
  }

  // Getters and Setters
  public ClientDTO getClient() {
    return client;
  }

  public void setClient(ClientDTO client) {
    this.client = client;
  }

  public List<AccountDTO> getAccounts() {
    return accounts;
  }

  public void setAccounts(List<AccountDTO> accounts) {
    this.accounts = accounts;
  }

  @Override
  public String toString() {
    return "ClientWithAccountsDTO{" +
        "client=" + client +
        ", accounts=" + accounts +
        '}';
  }
}
