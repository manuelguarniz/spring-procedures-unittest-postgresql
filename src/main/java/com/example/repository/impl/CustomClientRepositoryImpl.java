package com.example.repository.impl;

import com.example.dto.AccountDTO;
import com.example.dto.ClientDTO;
import com.example.repository.CustomClientRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomClientRepositoryImpl implements CustomClientRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public List<ClientDTO> getClientData(String identifier) {
    try {
      // Create stored procedure query for client data
      StoredProcedureQuery query = entityManager
          .createStoredProcedureQuery("get_client_data")
          .registerStoredProcedureParameter("p_identifier", String.class, ParameterMode.IN)
          .registerStoredProcedureParameter("p_client_cursor", void.class, ParameterMode.REF_CURSOR)
          .setParameter("p_identifier", identifier);

      // Execute the stored procedure
      query.execute();

      // Get client data from cursor
      List<ClientDTO> clients = new ArrayList<>();
      @SuppressWarnings("unchecked")
      List<Object[]> clientResults = query.getResultList();

      for (Object[] result : clientResults) {
        ClientDTO client = new ClientDTO(
            ((Number) result[0]).intValue(),
            (String) result[1],
            (String) result[2],
            (String) result[3],
            result[4] != null ? ((java.sql.Timestamp) result[4]).toLocalDateTime() : null);
        clients.add(client);
      }

      return clients;

    } catch (Exception e) {
      throw new RuntimeException("Error executing get_client_data procedure for client: " + identifier, e);
    }
  }

  @Override
  public List<AccountDTO> getClientAccounts(String identifier) {
    try {
      // Create stored procedure query for client accounts
      StoredProcedureQuery query = entityManager
          .createStoredProcedureQuery("get_client_accounts")
          .registerStoredProcedureParameter("p_identifier", String.class, ParameterMode.IN)
          .registerStoredProcedureParameter("p_accounts_cursor", void.class, ParameterMode.REF_CURSOR)
          .setParameter("p_identifier", identifier);

      // Execute the stored procedure
      query.execute();

      // Get accounts data from cursor
      List<AccountDTO> accounts = new ArrayList<>();
      @SuppressWarnings("unchecked")
      List<Object[]> accountResults = query.getResultList();

      for (Object[] result : accountResults) {
        AccountDTO account = new AccountDTO(
            ((Number) result[0]).intValue(),
            ((Number) result[1]).intValue(),
            (String) result[2],
            result[3] != null ? new BigDecimal(result[3].toString()) : null,
            result[4] != null ? ((java.sql.Timestamp) result[4]).toLocalDateTime() : null);
        accounts.add(account);
      }

      return accounts;

    } catch (Exception e) {
      throw new RuntimeException("Error executing get_client_accounts procedure for client: " + identifier, e);
    }
  }
}
