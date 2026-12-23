package com.skillbank.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="bookings")
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="skill_id",nullable=false)
    private Skill skill;
    @ManyToOne(optional=false) @JoinColumn(name="learner_id",nullable=false)
    private UserAccount learner;
    @ManyToOne(optional=false) @JoinColumn(name="teacher_id",nullable=false)
    private UserAccount teacher;
    @Column(nullable=false)
    private LocalDateTime startTime;
    @Column(nullable=false)
    private LocalDateTime endTime;
    @Column(nullable=false)
    private int duration;
    @Column(nullable=false,length=20)
    private String mode;
    @Column(nullable=false,length=300)
    private String meeting = "";
    @Column(nullable=false,length=500)
    private String note = "";
    @Column(nullable=false,length=20)
    private String status = "PENDING";
    @Column(nullable=false)
    private boolean learnerConfirmed = false;
    @Column(nullable=false)
    private boolean teacherConfirmed = false;
    @Column(length=500)
    private String disputeReason;
    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Booking() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id=id; }
    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill=skill; }
    public UserAccount getLearner() { return learner; }
    public void setLearner(UserAccount learner) { this.learner=learner; }
    public UserAccount getTeacher() { return teacher; }
    public void setTeacher(UserAccount teacher) { this.teacher=teacher; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime=startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime=endTime; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration=duration; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode=mode; }
    public String getMeeting() { return meeting; }
    public void setMeeting(String meeting) { this.meeting=meeting; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note=note; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status=status; }
    public boolean isLearnerConfirmed() { return learnerConfirmed; }
    public void setLearnerConfirmed(boolean learnerConfirmed) { this.learnerConfirmed=learnerConfirmed; }
    public boolean isTeacherConfirmed() { return teacherConfirmed; }
    public void setTeacherConfirmed(boolean teacherConfirmed) { this.teacherConfirmed=teacherConfirmed; }
    public String getDisputeReason() { return disputeReason; }
    public void setDisputeReason(String disputeReason) { this.disputeReason=disputeReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt=createdAt; }
}
