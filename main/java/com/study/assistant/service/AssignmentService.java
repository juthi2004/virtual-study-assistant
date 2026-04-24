package com.study.assistant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import com.study.assistant.entity.Assignment;
import com.study.assistant.repository.AssignmentRepository;

@Service
public class AssignmentService {

    @Autowired
    private AssignmentRepository assignmentRepository;

    public void saveAssignment(Assignment assignment){
        assignmentRepository.save(assignment);
    }
    public List<Assignment> getAllAssignments() {
    return assignmentRepository.findAll();
}
public List<Assignment> getByBatch(String batch) {
    return assignmentRepository.findByBatch(batch);
}
}