package com.study.assistant.repository;
import com.study.assistant.entity.User;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);
    List<User> findByRequestedBatchAndStatus(String batch, String status);
}