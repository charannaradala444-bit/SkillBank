package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="reviews")
public class Review {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional=false) @JoinColumn(name="booking_id",nullable=false,unique=true)
    private Booking booking;
    @ManyToOne(optional=false) @JoinColumn(name="learner_id",nullable=false)
    private UserAccount learner;
    @ManyToOne(optional=false) @JoinColumn(name="teacher_id",nullable=false)
    private UserAccount teacher;
    @Column(nullable=false)
    private int rating;
    @Column(nullable=false,length=500)
    private String comment;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Review() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking=booking; }
    public UserAccount getLearner() { return learner; }
    public void setLearner(UserAccount learner) { this.learner=learner; }
    public UserAccount getTeacher() { return teacher; }
    public void setTeacher(UserAccount teacher) { this.teacher=teacher; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating=rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment=comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
