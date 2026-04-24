package com.study.assistant.controller;

import com.study.assistant.entity.Note;
import com.study.assistant.entity.User;
import com.study.assistant.entity.Routine;
import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.study.assistant.repository.NoteRepository;
import com.study.assistant.repository.RoutineRepository;
import com.study.assistant.service.AssignmentService;
import com.study.assistant.service.NoteService;
import com.study.assistant.service.NoticeService;
import com.study.assistant.service.PdfService;
import com.study.assistant.service.UserService;

import jakarta.servlet.http.HttpSession;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.File;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class PageController {

    
    @Autowired
    private RoutineRepository routineRepository;
    @Autowired
private PdfService pdfService;
 @Autowired
    private NoticeService noticeService;
    @Autowired
    private AssignmentService assignmentService;
@GetMapping("/")
public String dashboard(HttpSession session, Model model) {
 User user = (User) session.getAttribute("user");
    if(user == null){
        return "redirect:/login";
    }
    model.addAttribute("user", user);
    String role = (String) session.getAttribute("role");
    model.addAttribute("role", role);
    String batch = (String) session.getAttribute("batch");
    if("cr".equals(user.getRole())){

    List<User> pendingStudents =
        userService.getPendingByBatch(user.getBatch());

    model.addAttribute("pendingStudents", pendingStudents);
}
    model.addAttribute("status", user.getStatus());
if("APPROVED".equals(user.getStatus())) {

  model.addAttribute("notices", noticeService.getByBatch(batch));
    model.addAttribute("assignments", assignmentService.getByBatch(batch));
    model.addAttribute("pdfList", pdfService.getByBatch(batch));
}
List<Note> notes = noteService.getByUser(user);
    model.addAttribute("notes", notes);
List<Routine> routines = routineRepository.findByUserId(user.getId().intValue());
LocalDate today = LocalDate.now();
LocalDate tomorrow = today.plusDays(1);
LocalDate yesterday = today.minusDays(1);


long deadlineCount = routines.stream()
    .filter(t -> "Pending".equals(t.getStatus())) 
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return taskDate != null && (taskDate.equals(today) || taskDate.equals(tomorrow)); 
    })
    .count();

model.addAttribute("deadlineCount", deadlineCount); 


List<Routine> deadlineTasks = routines.stream()
    .filter(t -> "Pending".equals(t.getStatus()))
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return (taskDate != null && (taskDate.equals(today) || taskDate.equals(tomorrow)));
    })
    .collect(Collectors.toList());

model.addAttribute("deadlineTasks", deadlineTasks);


List<Routine> latestActivities = routines.stream()
    .filter(t -> "Completed".equals(t.getStatus())) 
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return (taskDate != null && (taskDate.equals(today) || taskDate.equals(yesterday)));
    })
    .sorted((t1, t2) -> t2.getTaskDate().compareTo(t1.getTaskDate())) 
    .collect(Collectors.toList());

model.addAttribute("latestActivities", latestActivities);


    
        long total = routines.size();
        long completed = routines.stream().filter(r -> "Completed".equals(r.getStatus())).count();
        long pending = total - completed;
        double progressPercent = (total > 0) ? ((double) completed / total) * 100 : 0;

      Map<String, Double> subjectStats = routines.stream()
    .collect(Collectors.groupingBy(
        Routine::getTitle, 
        Collectors.collectingAndThen(
            Collectors.toList(),
            list -> {
                long comp = list.stream().filter(t -> "Completed".equals(t.getStatus())).count();
                return (double) Math.round((comp * 100.0) / list.size());
            }
        )
    ));
 model.addAttribute("routines", routines);
        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("pending", pending);
        model.addAttribute("percent", Math.round(progressPercent));
        model.addAttribute("subjectStats", subjectStats); 

        return "index"; 
    } 
    

    @GetMapping("/login")
    public String loginPage() {
        return "login"; 
    }
   @GetMapping("/delete-task/{id}")
public String deleteTask(@PathVariable("id") Long id, HttpSession session) {

    User user = (User) session.getAttribute("user");

    Routine routine = routineRepository.findById(id).orElse(null);

    if (routine != null && routine.getUserId().equals(user.getId().intValue())) {
        routineRepository.deleteById(id);
    }

    return "redirect:/";
}

@GetMapping("/complete-task/{id}")
public String completeTask(@PathVariable("id") Long id, HttpSession session) {

    User user = (User) session.getAttribute("user");

    Routine routine = routineRepository.findById(id).orElse(null);

    if (routine != null && routine.getUserId().equals(user.getId().intValue())) {
        routine.setStatus("Completed");
        routineRepository.save(routine);
    }

    return "redirect:/";
}


@GetMapping("/progress")
public String showProgress(HttpSession session,Model model) {
   User user = (User) session.getAttribute("user");

List<Routine> allTasks = routineRepository.findByUserId(user.getId().intValue());
LocalDate today = LocalDate.now();
LocalDate tomorrow = today.plusDays(1);
LocalDate yesterday = today.minusDays(1);

long deadlineCount = allTasks.stream()
    .filter(t -> "Pending".equals(t.getStatus())) 
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return (taskDate.equals(today) || taskDate.equals(tomorrow)); 
    })
    .count();

model.addAttribute("deadlineCount", deadlineCount); 



List<Routine> deadlineTasks = allTasks.stream()
    .filter(t -> "Pending".equals(t.getStatus()))
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return (taskDate != null && (taskDate.equals(today) || taskDate.equals(tomorrow)));
    })
    .collect(Collectors.toList());

model.addAttribute("deadlineTasks", deadlineTasks);


List<Routine> latestActivities = allTasks.stream()
    .filter(t -> "Completed".equals(t.getStatus())) 
    .filter(t -> {
        LocalDate taskDate = t.getTaskDate();
        return (taskDate != null && (taskDate.equals(today) || taskDate.equals(yesterday)));
    })
    .sorted((t1, t2) -> t2.getTaskDate().compareTo(t1.getTaskDate())) 
    .collect(Collectors.toList());

model.addAttribute("latestActivities", latestActivities);

    
    long totalTasks = allTasks.size();
    long completedTasks = allTasks.stream().filter(t -> "Completed".equals(t.getStatus())).count();
    long pendingTasks = totalTasks - completedTasks;
    double progressPercent = totalTasks > 0 ? ((double) completedTasks / totalTasks) * 100 : 0;

    
    Map<String, Double> subjectStats = allTasks.stream()
    .collect(Collectors.groupingBy(
        Routine::getTitle, 
        Collectors.collectingAndThen(
            Collectors.toList(),
            list -> {
                long comp = list.stream().filter(t -> "Completed".equals(t.getStatus())).count();
                return (double) Math.round((comp * 100.0) / list.size());
            }
        )
    ));

    model.addAttribute("completed", completedTasks);
    model.addAttribute("pending", pendingTasks);
    model.addAttribute("percent", progressPercent);
    model.addAttribute("subjectStats", subjectStats); 

    return "progress"; 
}
@Autowired
private UserService userService;

@GetMapping("/register")
public String registerPage() {
    return "register";
}

@PostMapping("/register")
public String registerUser(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String dept,
                           @RequestParam String batch) {

    // check user exists
    User existing = userService.findByUsername(username);

    if (existing != null) {
        return "redirect:/register?error";
    }

    User user = new User();
    user.setUsername(username);
    user.setPassword(password);
    user.setDept(dept);
    user.setRequestedBatch(batch);
    user.setRole("student"); // default
    user.setStatus("PENDING");
    user.setCreatedAt(java.time.LocalDateTime.now());

    userService.saveUser(user);

    return "redirect:/login";
}
// PageController.java


@PostMapping("/login")
public String loginProcess(@RequestParam String username,
                           @RequestParam String password,
                           HttpSession session) {

    User user = userService.findByUsername(username);

       if (user != null && user.getPassword().equals(password)) {
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole());
        session.setAttribute("batch", user.getBatch());
        session.setAttribute("user", user);
         session.setAttribute("status", user.getStatus()); 
         if(user.getRole().equalsIgnoreCase("cr")){
        user.setStatus("APPROVED");   
    }

        return "redirect:/";
    }

    return "redirect:/login?error";
}
@PostMapping("/request-batch-change")
public String requestBatchChange(
    @RequestParam String batch,
                                 HttpSession session){

    User user = (User) session.getAttribute("user");
 
    user.setRequestedBatch(batch);
    user.setStatus("PENDING"); 

    userService.saveUser(user);

    return "redirect:/?requested";
}

    @PostMapping("/add-task")
    public String addTask(@RequestParam String title, 
                          @RequestParam String description, 
                          @RequestParam String taskDate, 
                          @RequestParam String taskTime,
                        HttpSession session) {
        User user = (User) session.getAttribute("user");
        Routine routine = new Routine();
        routine.setTitle(title);
        routine.setDescription(description);
        routine.setTaskDate(LocalDate.parse(taskDate));
        routine.setTaskTime(LocalTime.parse(taskTime));
        routine.setUserId(user.getId().intValue());
        routine.setStatus("Pending");

        routineRepository.save(routine); 
        return "redirect:/"; 
}




@Autowired
private NoteService noteService;
// get all notes
@GetMapping("/api/notes")
@ResponseBody
public List<Note> getAllNotes(HttpSession session){

    User user = (User) session.getAttribute("user");

    return noteService.getByUser(user);
}


// save note
@PostMapping("/api/notes")
@ResponseBody
public Note saveNote(@RequestBody Note note, HttpSession session){

    User user = (User) session.getAttribute("user");

    note.setCreatedDate(LocalDate.now());
     note.setUser(user);
    return noteService.saveNote(note);
}
@Autowired
private NoteRepository noteRepository;

@GetMapping("/api/notes/titles")
@ResponseBody
public List<String> getNoteTitles(HttpSession session) {
User user = (User) session.getAttribute("user");
    List<Note> notes = noteRepository.findByUser(user); 

    List<String> titles = new ArrayList<>();

    for (Note note : notes) {
        if(note.getTitle() != null && !note.getTitle().isEmpty()){
            titles.add(note.getTitle());
        }
    }

    return titles;
}
// delete note
@DeleteMapping("/api/notes/{id}")
@ResponseBody
public void deleteNote(@PathVariable Long id, HttpSession session){

    User user = (User) session.getAttribute("user");

    Note note = noteService.getNoteById(id);

    if(note != null && note.getUser().getId().equals(user.getId())){
        noteService.deleteNote(id);
    }
}


// get single note
@GetMapping("/api/notes/{id}")
@ResponseBody
public Note getNote(@PathVariable Long id, HttpSession session){

    User user = (User) session.getAttribute("user");

    Note note = noteService.getNoteById(id);

   if(note != null && note.getUser().getId().equals(user.getId())){
        return note;
    }

    return null;
}

@PostMapping("/api/upload-image")
@ResponseBody
public String uploadImage(@RequestParam("file") MultipartFile file,HttpSession session) {

    try {
   User user = (User) session.getAttribute("user");

        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        File folder = new File(uploadDir);

        if(!folder.exists()){
            folder.mkdirs();
        }

        String fileName = user.getId() + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path path = Paths.get(uploadDir + fileName);

        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        

        return "/uploads/" + fileName;

    }
    catch (Exception e){
        e.printStackTrace();
        return "error";
    }

}
@PostMapping("/api/notes/upload-note-pdf")
@ResponseBody
public Note uploadPdf(@RequestParam("file") MultipartFile file,
                      @RequestParam("title") String title,
                      HttpSession session) {

    try {
        User user = (User) session.getAttribute("user");

        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        File destination = new File(uploadDir + fileName);
        file.transferTo(destination);

        Note note = new Note();
        note.setTitle(title);
        note.setFilePath("/uploads/" + fileName);
        note.setCreatedDate(LocalDate.now());
        note.setUser(user); 

        return noteService.saveNote(note);

    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Upload failed");
    }
}




}