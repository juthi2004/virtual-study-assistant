package com.study.assistant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.study.assistant.repository.RoutineRepository;
import com.study.assistant.entity.Routine;

@Service
public class RoutineService {

    @Autowired
    private RoutineRepository routineRepository;

    public Routine saveRoutine(Routine routine){
        return routineRepository.save(routine);
    }
}