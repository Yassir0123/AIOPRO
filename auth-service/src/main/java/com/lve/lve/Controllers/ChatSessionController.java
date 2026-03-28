package com.lve.lve.Controllers;

import com.lve.lve.Models.AiMessage;
import com.lve.lve.Models.ChatSession;
import com.lve.lve.Models.Compte;
import com.lve.lve.Repository.AiMessageRepository;
import com.lve.lve.Repository.ChatSessionRepository;
import com.lve.lve.Repository.CompteRepository;
import com.lve.lve.Security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:5173", maxAge = 3600, allowCredentials="true")
public class ChatSessionController {

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private AiMessageRepository aiMessageRepository;

    @Autowired
    private CompteRepository compteRepository;

    private Compte getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return compteRepository.findById(userDetails.getId()).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/sessions")
    public ResponseEntity<?> getUserSessions() {
        Compte compte = getCurrentUser();
        List<ChatSession> sessions = chatSessionRepository.findByCompteOrderByCreatedAtDesc(compte);
        List<SessionDto> dtos = sessions.stream().map(s -> new SessionDto(s.getId(), s.getTitle(), s.getCreatedAt().toString())).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/sessions")
    public ResponseEntity<?> createSession() {
        Compte compte = getCurrentUser();
        ChatSession session = new ChatSession("New Conversation", compte);
        session = chatSessionRepository.save(session);
        return ResponseEntity.ok(new SessionDto(session.getId(), session.getTitle(), session.getCreatedAt().toString()));
    }

    @GetMapping("/sessions/{id}/messages")
    public ResponseEntity<?> getSessionMessages(@PathVariable Integer id) {
        Compte compte = getCurrentUser();
        ChatSession session = chatSessionRepository.findById(id).orElseThrow(() -> new RuntimeException("Session not found"));
        
        if (!session.getCompte().getId().equals(compte.getId())) {
            return ResponseEntity.status(403).body("Unauthorized access to session");
        }

        List<AiMessage> messages = aiMessageRepository.findBySessionOrderByCreatedAtAsc(session);
        List<MessageDto> dtos = messages.stream().map(m -> new MessageDto(m.getId(), m.getRole(), m.getContent())).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    public static class SessionDto {
        public Integer id;
        public String title;
        public String createdAt;
        public SessionDto(Integer id, String title, String createdAt) { this.id = id; this.title = title; this.createdAt = createdAt; }
    }

    public static class MessageDto {
        public Integer id;
        public String role;
        public String content;
        public MessageDto(Integer id, String role, String content) { this.id = id; this.role = role; this.content = content;}
    }
}
