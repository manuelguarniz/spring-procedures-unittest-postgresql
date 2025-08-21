package com.example.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account", schema = "public")
public class Account {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", columnDefinition = "serial")
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_client", nullable = false)
  private Client client;

  @Column(name = "account_number", nullable = false, length = 100)
  private String accountNumber;

  @Column(name = "current_amount", precision = 10, scale = 3)
  private BigDecimal currentAmount;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  // Constructors
  public Account() {
    this.createdAt = LocalDateTime.now();
  }

  public Account(Client client, String accountNumber, BigDecimal currentAmount) {
    this();
    this.client = client;
    this.accountNumber = accountNumber;
    this.currentAmount = currentAmount;
  }

  // Getters and Setters
  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public Client getClient() {
    return client;
  }

  public void setClient(Client client) {
    this.client = client;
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
    return "Account{" +
        "id=" + id +
        ", clientId=" + (client != null ? client.getId() : null) +
        ", accountNumber='" + accountNumber + '\'' +
        ", currentAmount=" + currentAmount +
        ", createdAt=" + createdAt +
        '}';
  }
}
