package com.example.springserver.repository;

import com.example.springserver.repository.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findBySenderOrRecipient(String sender, String recipient);
}

