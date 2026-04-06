package com.pgfinder.service.impl;

import com.pgfinder.dto.AuthRequest;
import com.pgfinder.dto.AuthResponse;
import com.pgfinder.dto.LoginRequest;
import com.pgfinder.exception.BadRequestException;
import com.pgfinder.model.Role;
import com.pgfinder.model.User;
import com.pgfinder.repository.UserRepository;
import com.pgfinder.security.JwtTokenProvider;
import com.pgfinder.security.UserPrincipal;
import com.pgfinder.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        Role role;
        if ("STUDENT".equalsIgnoreCase(request.getRole()) || "ROLE_STUDENT".equalsIgnoreCase(request.getRole())) {
            role = Role.ROLE_STUDENT;
        } else if ("OWNER".equalsIgnoreCase(request.getRole()) || "ROLE_OWNER".equalsIgnoreCase(request.getRole())) {
            role = Role.ROLE_OWNER;
        } else {
            throw new BadRequestException("Invalid role");
        }

        User user = new User(request.getName(), request.getEmail(), passwordEncoder.encode(request.getPassword()), role);
        userRepository.save(user);

        String token = jwtTokenProvider.createToken(user.getEmail(), role.name());
        return new AuthResponse(token);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String token = jwtTokenProvider.createToken(principal.getUsername(), principal.getAuthorities().iterator().next().getAuthority());
        return new AuthResponse(token);
    }
}
