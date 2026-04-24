package com.study.assistant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.study.assistant.entity.Pdf;
import java.util.List;
public interface PdfRepository extends JpaRepository<Pdf, Long> {
List<Pdf> findByBatch(String batch);
}