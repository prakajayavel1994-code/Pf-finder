package com.pgfinder.service;

import com.pgfinder.dto.ChatRequest;
import com.pgfinder.dto.ChatResponse;

public interface ChatService {
    ChatResponse chat(ChatRequest request);
}
