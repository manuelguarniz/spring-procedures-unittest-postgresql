package com.example.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "client", schema = "public")
public class Client {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", columnDefinition = "serial")
  private Integer id;

  @Column(name = "name", nullable = false, length = 200)
  private String name;

  @Column(name = "identifier", nullable = false, length = 50, unique = true)
  private String identifier;

  @Column(name = "email", length = 500)
  private String email;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  // Constructors
  public Client() {
    this.createdAt = LocalDateTime.now();
  }

  public Client(String name, String identifier, String email) {
    this();
    this.name = name;
    this.identifier = identifier;
    this.email = email;
  }

  // Getters and Setters
  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getIdentifier() {
    return identifier;
  }

  public void setIdentifier(String identifier) {
    this.identifier = identifier;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  @Override
  public String toString() {
    return "Client{" +
        "id=" + id +
        ", name='" + name + '\'' +
        ", identifier='" + identifier + '\'' +
        ", email='" + email + '\'' +
        ", createdAt=" + createdAt +
        '}';
  }
}
