package com.study.assistant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.study.assistant.entity.Note;
import com.study.assistant.entity.User;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUser(User user);
}