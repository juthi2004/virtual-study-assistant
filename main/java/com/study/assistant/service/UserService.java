package com.study.assistant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.study.assistant.entity.User;
import com.study.assistant.repository.UserRepository;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public void saveUser(User user) {
        userRepository.save(user);
    }
    public User getById(Long id){
    return userRepository.findById(id).orElse(null);
}

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
   
    public List<User> getPendingByBatch(String batch){
    return userRepository.findByRequestedBatchAndStatus(batch, "PENDING");
}
}
