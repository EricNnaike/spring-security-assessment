package com.example.sampleapplication.service;

import com.example.coresecuritystarter.model.UserPrincipal;
import com.example.coresecuritystarter.services.JwtService;
import com.example.sampleapplication.dto.LoginRequest;
import com.example.sampleapplication.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(userPrincipal);

        return LoginResponse.builder()
                .token(token)
                .userId(userPrincipal.getUserId())
                .username(userPrincipal.getUsername())
                .roles(userPrincipal.getRoles())
                .build();
    }
}
