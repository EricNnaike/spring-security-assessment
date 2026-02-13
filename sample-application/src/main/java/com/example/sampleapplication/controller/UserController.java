package com.example.sampleapplication.controller;

import com.example.coresecuritystarter.model.UserPrincipal;
import com.example.sampleapplication.dto.UserResponse;
import com.example.sampleapplication.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        UserResponse user = userService.getUserByUsername(userPrincipal.getUsername());
        return ResponseEntity.ok(user);
    }
}
