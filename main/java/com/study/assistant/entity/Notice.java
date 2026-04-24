package com.study.assistant.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String batch;
    private LocalDateTime createdAt;
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    public String getBatch() {        // 🔥 ADD
        return batch;
    }

    public void setBatch(String batch) {   // 🔥 ADD
        this.batch = batch;
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt=createdAt;
    }
}