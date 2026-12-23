package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="skills")
public class Skill {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="teacher_id",nullable=false)
    private UserAccount teacher;
    @Column(nullable=false,length=100)
    private String title;
    @Column(nullable=false,length=60)
    private String category;
    @Column(nullable=false,length=30)
    private String level;
    @Column(nullable=false,length=1000)
    private String description;
    @Column(nullable=false)
    private boolean active = true;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Skill() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public UserAccount getTeacher() { return teacher; }
    public void setTeacher(UserAccount teacher) { this.teacher=teacher; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title=title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category=category; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level=level; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description=description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active=active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
