package com.example.controller;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.dto.ClientWithAccountsDTO;
import com.example.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

  private final ClientService clientService;

  @Autowired
  public ClientController(ClientService clientService) {
    this.clientService = clientService;
  }

  /**
   * Get client with accounts using stored procedures
   * 
   * @param identifier the client identifier
   * @return ClientWithAccountsDTO containing client and accounts data
   */
  @GetMapping("/{identifier}/accounts")
  public ResponseEntity<ClientWithAccountsDTO> getClientWithAccounts(@PathVariable String identifier) {
    try {
      ClientWithAccountsDTO result = clientService.getClientWithAccounts(identifier);
      return ResponseEntity.ok(result);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Get only client data using stored procedure
   * 
   * @param identifier the client identifier
   * @return ClientDTO containing client data
   */
  @GetMapping("/{identifier}")
  public ResponseEntity<ClientDTO> getClientData(@PathVariable String identifier) {
    try {
      ClientDTO result = clientService.getClientData(identifier);
      return ResponseEntity.ok(result);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Get only client accounts using stored procedure
   * 
   * @param identifier the client identifier
   * @return List of AccountDTO containing accounts data
   */
  @GetMapping("/{identifier}/accounts-only")
  public ResponseEntity<List<AccountDTO>> getClientAccounts(@PathVariable String identifier) {
    try {
      List<AccountDTO> result = clientService.getClientAccounts(identifier);
      return ResponseEntity.ok(result);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Health check endpoint for this controller
   * 
   * @return simple health message
   */
  @GetMapping("/health")
  public String health() {
    return "Client Controller is running";
  }
}
