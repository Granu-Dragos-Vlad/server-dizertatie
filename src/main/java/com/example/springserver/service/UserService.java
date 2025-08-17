package com.example.springserver.service;

import com.example.springserver.repository.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {

    void addUser(String username,String email, String password);

    Boolean deleteUser(Long id);

    List<User> getAllUsers();

    User getUserById(Long id);

    boolean authenticate(String email, String password);

    boolean resetPassword(String email, String newPassword);

    String hashPassword(String password);
}