package com.study.assistant.service;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.study.assistant.entity.Pdf;
import com.study.assistant.repository.PdfRepository;
@Service
public class PdfService {

    @Autowired
    private PdfRepository pdfRepository;

    public void savePdf(Pdf pdf){

    System.out.println("Repository save called");

    pdfRepository.save(pdf);
}
    public List<Pdf> getAllPdfs() {
    return pdfRepository.findAll();
}
public List<Pdf> getByBatch(String batch) {
    return pdfRepository.findByBatch(batch);
}
}