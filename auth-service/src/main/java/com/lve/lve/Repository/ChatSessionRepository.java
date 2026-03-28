package com.lve.lve.Repository;

import com.lve.lve.Models.ChatSession;
import com.lve.lve.Models.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Integer> {
    List<ChatSession> findByCompteOrderByCreatedAtDesc(Compte compte);
}
