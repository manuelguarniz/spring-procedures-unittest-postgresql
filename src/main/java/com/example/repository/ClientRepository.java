package com.example.repository;

import com.example.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {

  /**
   * Find client by identifier
   * 
   * @param identifier the client identifier
   * @return Optional containing the client if found
   */
  Optional<Client> findByIdentifier(String identifier);

  /**
   * Check if client exists by identifier
   * 
   * @param identifier the client identifier
   * @return true if client exists, false otherwise
   */
  boolean existsByIdentifier(String identifier);
}
