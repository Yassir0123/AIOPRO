package com.lve.lve.Repository;

import com.lve.lve.Models.AiMessage;
import com.lve.lve.Models.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Integer> {
    List<AiMessage> findBySessionOrderByCreatedAtAsc(ChatSession session);
}
