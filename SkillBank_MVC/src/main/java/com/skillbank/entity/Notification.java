package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="notifications")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_id",nullable=false)
    private UserAccount user;
    @Column(nullable=false,length=300)
    private String message;
    @Column(nullable=false)
    private boolean seen = false;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Notification() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user=user; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message=message; }
    public boolean isSeen() { return seen; }
    public void setSeen(boolean seen) { this.seen=seen; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
