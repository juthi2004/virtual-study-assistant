package com.study.assistant.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String image;
    private String batch;
     private LocalDateTime createdAt;
    
    // Getter Setter

    public Long getId() {
        return id;
    }
 public void setId(Long id) {
        this.id = id;
    }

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

      public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
     public String getBatch() {        
        return batch;
    }

    public void setBatch(String batch) {  
        this.batch = batch;
    }
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt=createdAt;
    }
}