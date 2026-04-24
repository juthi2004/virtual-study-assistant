package com.study.assistant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    private String username;
    private String password;
    private String role;
    private String dept;
    private String batch;
    private LocalDateTime createdAt;
    
    
private String status;          // PENDING / APPROVED
private String requestedBatch;  // batch change request
    // Getter Setter
    public Long getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
        public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
        public String getRequestedBatch() { return requestedBatch; }
    public void setRequestedBatch(String requestedBatch) { this.requestedBatch = requestedBatch; }

    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }

    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}