package com.example.springserver.controller;

import com.example.springserver.repository.ChatRepository;
import com.example.springserver.repository.entity.Chat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

    @Autowired
    private ChatRepository chatRepository;


    @PostMapping
    public Chat saveMessage(@RequestBody Chat message) {
        message.setTimestamp(LocalDateTime.now());
        return chatRepository.save(message);
    }

    @GetMapping("/{username}")
    public List<Chat> getMessagesForUser(@PathVariable String username) {
        return chatRepository.findBySenderOrRecipient(username, username);
    }
}
