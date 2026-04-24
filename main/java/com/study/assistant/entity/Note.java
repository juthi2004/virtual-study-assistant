package com.study.assistant.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "notes")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Lob
    private String text;

    private String color;

private LocalDate createdDate;
 // images saved as JSON array of base64 or urls
    @Lob
    private String imagePath;
    private String filePath;
      @ManyToOne
    @JoinColumn(name = "user_id")   // 🔥 link with User
    private User user;
    // getters and setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() {
    return user;
}

public void setUser(User user) {
    this.user = user;
}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public LocalDate getCreatedDate() { return createdDate; }

public void setCreatedDate(LocalDate createdDate) {
    this.createdDate = createdDate;
}
public String getImagePath() { return imagePath; }

public void setImagePath(String imagePath) {
    this.imagePath = imagePath;
}   
public String getFilePath() { return filePath; }

public void setFilePath(String filePath) {
    this.filePath = filePath;
}
}