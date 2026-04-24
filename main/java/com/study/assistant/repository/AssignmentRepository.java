package com.study.assistant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.study.assistant.entity.Assignment;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
List<Assignment> findByBatch(String batch);
}