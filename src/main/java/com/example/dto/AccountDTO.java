package com.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDTO {
  private Integer id;
  private Integer idClient;
  private String accountNumber;
  private BigDecimal currentAmount;
  private LocalDateTime createdAt;

  // Constructors
  public AccountDTO() {
  }

  public AccountDTO(Integer id, Integer idClient, String accountNumber, BigDecimal currentAmount,
      LocalDateTime createdAt) {
    this.id = id;
    this.idClient = idClient;
    this.accountNumber = accountNumber;
    this.currentAmount = currentAmount;
    this.createdAt = createdAt;
  }

  // Getters and Setters
  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public Integer getIdClient() {
    return idClient;
  }

  public void setIdClient(Integer idClient) {
    this.idClient = idClient;
  }

  public String getAccountNumber() {
    return accountNumber;
  }

  public void setAccountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
  }

  public BigDecimal getCurrentAmount() {
    return currentAmount;
  }

  public void setCurrentAmount(BigDecimal currentAmount) {
    this.currentAmount = currentAmount;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  @Override
  public String toString() {
    return "AccountDTO{" +
        "id=" + id +
        ", idClient=" + idClient +
        ", accountNumber='" + accountNumber + '\'' +
        ", currentAmount=" + currentAmount +
        ", createdAt=" + createdAt +
        '}';
  }
}
