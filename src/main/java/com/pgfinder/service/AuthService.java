package com.pgfinder.service;

import com.pgfinder.dto.AuthRequest;
import com.pgfinder.dto.AuthResponse;
import com.pgfinder.dto.LoginRequest;

public interface AuthService {
    AuthResponse register(AuthRequest request);
    AuthResponse login(LoginRequest request);
}
