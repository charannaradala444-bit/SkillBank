package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="ledger")
public class WalletEntry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_id",nullable=false)
    private UserAccount user;
    @ManyToOne @JoinColumn(name="booking_id")
    private Booking booking;
    @Column(nullable=false)
    private int amount;
    @Column(nullable=false,length=30)
    private String entryType;
    @Column(nullable=false,length=255)
    private String description;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public WalletEntry() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user=user; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking=booking; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount=amount; }
    public String getEntryType() { return entryType; }
    public void setEntryType(String entryType) { this.entryType=entryType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description=description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
