package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="messages")
public class Message {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="booking_id",nullable=false)
    private Booking booking;
    @ManyToOne(optional=false) @JoinColumn(name="sender_id",nullable=false)
    private UserAccount sender;
    @Column(nullable=false,length=1000)
    private String body;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Message() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking=booking; }
    public UserAccount getSender() { return sender; }
    public void setSender(UserAccount sender) { this.sender=sender; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body=body; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
