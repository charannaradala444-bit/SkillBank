package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="users")
public class UserAccount {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,length=100)
    private String name;
    @Column(nullable=false,unique=true,length=160)
    private String email;
    @Column(nullable=false,length=100)
    private String passwordHash;
    @Column(nullable=false,length=20)
    private String role = "STUDENT";
    @Column(nullable=false,length=100)
    private String department;
    @Column(nullable=false,length=600)
    private String bio = "";
    @Column(nullable=false,length=400)
    private String interests = "";
    @Column(nullable=false)
    private int balance = 60;
    @Column(nullable=false)
    private boolean active = true;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public UserAccount() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public String getName() { return name; }
    public void setName(String name) { this.name=name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email=email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash=passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role=role; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department=department; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio=bio; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests=interests; }
    public int getBalance() { return balance; }
    public void setBalance(int balance) { this.balance=balance; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active=active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
