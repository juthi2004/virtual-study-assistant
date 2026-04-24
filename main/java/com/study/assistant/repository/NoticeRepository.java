package com.study.assistant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.study.assistant.entity.Notice;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    
List<Notice> findByBatch(String batch);
}
