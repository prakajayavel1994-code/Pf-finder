package com.pgfinder.service.impl;

import com.pgfinder.dto.ChatRequest;
import com.pgfinder.dto.ChatResponse;
import com.pgfinder.service.ChatService;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService {

    @Override
    public ChatResponse chat(ChatRequest request) {
        String msg = request.getMessage().trim().toLowerCase();
        String response;
        if (msg.contains("rent")) {
            response = "Rental prices depend on location. Please share your budget and we can help you more.";
        } else if (msg.contains("nearby") || msg.contains("find")) {
            response = "Use /api/pg/nearby?lat=...&lng=... to find nearby PGs.";
        } else {
            response = "Hi! I am a mock assistant. How can I help you with PG search?";
        }
        return new ChatResponse(response);
    }
}
