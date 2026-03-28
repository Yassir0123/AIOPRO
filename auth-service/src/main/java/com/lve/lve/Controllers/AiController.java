package com.lve.lve.Controllers;

import com.lve.lve.Dto.ai.AiChatRequest;
import com.lve.lve.Models.AiMessage;
import com.lve.lve.Models.ChatSession;
import com.lve.lve.Models.Compte;
import com.lve.lve.Repository.AiMessageRepository;
import com.lve.lve.Repository.ChatSessionRepository;
import com.lve.lve.Repository.CompteRepository;
import com.lve.lve.Security.UserDetailsImpl;
import com.lve.lve.Services.AiService;
import com.lve.lve.Dto.ai.ChatMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173", maxAge = 3600, allowCredentials="true")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private ChatSessionRepository chatSessionRepository;

    @Autowired
    private AiMessageRepository aiMessageRepository;

    @Autowired
    private CompteRepository compteRepository;

    private Compte getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return compteRepository.findById(userDetails.getId()).orElse(null);
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody AiChatRequest request) {
        Compte compte = getCurrentUser();
        if (compte == null) return ResponseEntity.status(401).build();

        ChatSession session;
        if (request.getSessionId() == null) {
            String title = request.getContent().length() > 25 ? request.getContent().substring(0, 25) + "..." : request.getContent();
            session = new ChatSession(title, compte);
            session = chatSessionRepository.save(session);
        } else {
            session = chatSessionRepository.findById(request.getSessionId()).orElseThrow();
            if (!session.getCompte().getId().equals(compte.getId())) {
                return ResponseEntity.status(403).build();
            }
            // Dynamic title update if this is the first real message
            if ("New Conversation".equals(session.getTitle())) {
                String newTitle = request.getContent().length() > 25 ? request.getContent().substring(0, 25) + "..." : request.getContent();
                session.setTitle(newTitle);
                chatSessionRepository.save(session);
            }
        }

        // Save User Message
        AiMessage userMsg = new AiMessage(session, "user", request.getContent());
        aiMessageRepository.save(userMsg);

        // Fetch History
        List<AiMessage> history = aiMessageRepository.findBySessionOrderByCreatedAtAsc(session);
        List<ChatMessage> dtoHistory = history.stream()
            .map(m -> new ChatMessage(m.getRole(), m.getContent()))
            .collect(Collectors.toList());

        // Ask AI
        String reply = aiService.generateChatResponse(dtoHistory);

        // Save AI Message
        AiMessage aiMsg = new AiMessage(session, "assistant", reply);
        aiMessageRepository.save(aiMsg);

        return ResponseEntity.ok(new ChatResponseDto(reply, session.getId()));
    }
    
    public static class ChatResponseDto {
        private String reply;
        private Integer sessionId;
        public ChatResponseDto(String reply, Integer sessionId) { this.reply = reply; this.sessionId = sessionId; }
        public String getReply() { return reply; }
        public void setReply(String reply) { this.reply = reply; }
        public Integer getSessionId() { return sessionId; }
        public void setSessionId(Integer sessionId) { this.sessionId = sessionId; }
    }
}
