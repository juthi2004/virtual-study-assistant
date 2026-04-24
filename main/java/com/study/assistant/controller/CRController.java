package com.study.assistant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.study.assistant.entity.Notice;
import com.study.assistant.entity.User;
import com.study.assistant.service.NoticeService;
import com.study.assistant.service.AssignmentService;
import com.study.assistant.service.PdfService;
import com.study.assistant.service.UserService;
import com.study.assistant.entity.Assignment;
import com.study.assistant.entity.Pdf;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cr")
public class CRController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/panel")
    public String crPanel(HttpSession session,Model model) {

        String role = (String) session.getAttribute("role");

        if (!"cr".equals(role)) {
            return "redirect:/";
        }
    List<Notice> notices = noticeService.getAllNotices();
    model.addAttribute("notices", notices);
    
        return "cr-panel";
    }
    @GetMapping("/delete-notice/{id}")
public String deleteNotice(@PathVariable Long id, HttpSession session) {

    String role = (String) session.getAttribute("role");

    if (!"cr".equals(role)) {
        return "redirect:/";
    }

    noticeService.deleteNotice(id);

    return "redirect:/";
}

    @PostMapping("/add-notice")
    public String addNotice(@RequestParam String title,
                            @RequestParam String description,
                            @RequestParam String batch, 
                            HttpSession session) {
                                 batch = (String) session.getAttribute("batch");
System.out.println("Batch received: " + batch);
        Notice notice = new Notice();
        notice.setTitle(title);
        notice.setDescription(description);
        notice.setBatch(batch);
        notice.setCreatedAt(LocalDateTime.now());

        noticeService.saveNotice(notice);

        return "redirect:/";
    }
    
    @Autowired
private AssignmentService assignmentService;
 @PostMapping("/add-assignment")
public String addAssignment(@RequestParam String title,
                           @RequestParam String description,
                           @RequestParam(required = false) MultipartFile image,
                           @RequestParam String batch,
                         HttpSession session) throws IOException {
  batch = (String) session.getAttribute("batch");
    Assignment assignment = new Assignment();
    assignment.setTitle(title);
    assignment.setDescription(description);
    assignment.setBatch(batch);
    assignment.setCreatedAt(LocalDateTime.now());

    
    if (image != null && !image.isEmpty()) {

        String fileName = System.currentTimeMillis() + "_" +
                image.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");

        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        File file = new File(uploadDir + fileName);
        image.transferTo(file);

        assignment.setImage(fileName);
    }

    assignmentService.saveAssignment(assignment);

    return "redirect:/";
}
    
  @Autowired
private PdfService pdfService;

@PostMapping("/upload-pdf")
public String uploadPdf(@RequestParam String title,
                        @RequestParam("pdfFile") MultipartFile pdfFile,
                        @RequestParam String batch,
                    HttpSession session) {
 batch = (String) session.getAttribute("batch");
    if (pdfFile.isEmpty()) {
         System.out.println("TEST FAIL : File is empty");
        return "redirect:/";
    }
    try {
        String fileName = System.currentTimeMillis() + "_" + pdfFile.getOriginalFilename();

        String uploadDir = System.getProperty("user.dir") + "/uploads/pdfs/";

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        File file = new File(uploadDir + fileName);
        pdfFile.transferTo(file);
        Pdf pdf = new Pdf();
        pdf.setTitle(title);
        pdf.setFileName(fileName);
        pdf.setBatch(batch);
        pdf.setCreatedAt(LocalDateTime.now());
        pdfService.savePdf(pdf);
        System.out.println("Service call completed");
    } catch (Exception e) {
        e.printStackTrace();
    }
    return "redirect:/";
}

@Autowired
    private UserService userService;
@PostMapping("/approve/{id}")
public String approveStudent(@PathVariable Long id, HttpSession session){

    User cr = (User) session.getAttribute("user");
    User student = userService.getById(id);
  
    
   if(!cr.getBatch().equals(student.getRequestedBatch())){
        return "redirect:/";
    }
  if(student.getRequestedBatch() != null &&
       student.getRequestedBatch().equals(cr.getBatch())){
   
    student.setBatch(student.getRequestedBatch());
    student.setRequestedBatch(null);
    student.setStatus("APPROVED");
    userService.saveUser(student);
       }
    return "redirect:/";
}
@PostMapping("/approve-change/{id}")
public String approveBatchChange(@PathVariable Long id,
                                 HttpSession session){

    User cr = (User) session.getAttribute("user");
    User student = userService.getById(id);

    if(student.getRequestedBatch() != null &&
       student.getRequestedBatch().equals(cr.getBatch())){

        student.setBatch(student.getRequestedBatch());
        student.setRequestedBatch(null);
        student.setStatus("APPROVED");

        userService.saveUser(student);
    }

    return "redirect:/cr/panel/";
}
}