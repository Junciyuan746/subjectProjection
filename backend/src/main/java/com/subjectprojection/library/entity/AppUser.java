package com.subjectprojection.library.entity;

import com.subjectprojection.library.enums.RoleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class AppUser {
    public static final int INITIAL_CREDIT_SCORE = 100;

    @Id
    private String id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(name = "password_hash")
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private RoleType role;
    @Column(name = "credit_score")
    private Integer creditScore;
    @Column(name = "cancel_count")
    private Integer cancelCount;
    @Column(name = "total_credit_deducted")
    private Integer totalCreditDeducted;
    @Column(name = "created_at")
    private Instant createdAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public RoleType getRole() { return role; }
    public void setRole(RoleType role) { this.role = role; }
    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
    public Integer getCancelCount() { return cancelCount; }
    public void setCancelCount(Integer cancelCount) { this.cancelCount = cancelCount; }
    public Integer getTotalCreditDeducted() { return totalCreditDeducted; }
    public void setTotalCreditDeducted(Integer totalCreditDeducted) { this.totalCreditDeducted = totalCreditDeducted; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
