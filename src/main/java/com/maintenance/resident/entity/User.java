package com.maintenance.resident.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   // Name
    @NotBlank(message = "Nmae is Required")
    private String name;

    // EMAIL
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid Email")
    @Column(unique = true)
    private  String email;

    // PASSWORD
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Password is required")
    private String password;


    //USER ROLE
    @Enumerated(EnumType.STRING)
    private UserRole role;

    private LocalDateTime createdAt;


   // Why @PrePersist?
    // New User database lo first time save avvadaniki mundhu
   //ee method automatic ga execute avutundi.

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public Long getId() {
        return id;
    }
}
