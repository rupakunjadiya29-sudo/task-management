package com.example.task_management.controller;

import com.example.task_management.dto.UserProfileUpdateRequest;
import com.example.task_management.entity.User;
import com.example.task_management.service.UserService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get logged-in user's profile
    @GetMapping("/me")
    public User getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return userService.getMyProfile(email);
    }

    // Update logged-in user's profile
    @PutMapping("/me")
    public User updateMyProfile(
            @Valid @RequestBody UserProfileUpdateRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        return userService.updateMyProfile(email, request);
    }
}