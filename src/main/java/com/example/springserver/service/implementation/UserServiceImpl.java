package com.example.springserver.service.implementation;

import com.example.springserver.exception.EmailAlreadyExistsException;
import com.example.springserver.exception.UserAlreadyExistsException;
import com.example.springserver.exception.UserNotFoundException;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.User;
import com.example.springserver.service.UserService;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository ur)
    {
        this.userRepository=ur;
    }
    @Override
    public void addUser(String username, String email, String password)
    {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException("User already exists!");
        }
        if(userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Email is linked to another account!");
        }
        User user= new User(username,email,password);
        user.setPassword(hashPassword(password));
        userRepository.save(user);
    }
    @Override
    public Boolean deleteUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if(user.isPresent())
        {
            userRepository.delete(user.get());
        }
        else
        {
            throw new UserNotFoundException("User not found!");
        }
        return true;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        Optional<User> user = userRepository.findById(id);
        if(user.isPresent())
        {
            return user.get();
        }
        else
        {
            throw new UserNotFoundException("User not found with id "+ id);
        }
    }

    @Override
    public boolean authenticate(String email, String password) {

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();


            return hashPassword(password).equals(user.getPassword());
        }

        return false;
    }

    @Override
    public boolean resetPassword(String email, String newPassword) {

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException("User doesn't exist");
        }

        User user = optionalUser.get();
        user.setPassword(hashPassword(newPassword));
        userRepository.save(user);

        return true;
    }

    @Override
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashedBytes) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }



}
