package com.example.task_management.service;

import com.example.task_management.dto.AuthResponse;
import com.example.task_management.dto.LoginRequest;
import com.example.task_management.dto.RegisterRequest;
import com.example.task_management.dto.UserProfileUpdateRequest;

import com.example.task_management.entity.User;
import com.example.task_management.entity.UserRole;

import com.example.task_management.exception.UserNotFoundException;

import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TaskRepository taskRepository;

    // Constructor
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TaskRepository taskRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.taskRepository = taskRepository;
    }

    // Register User
    public User registerUser(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);

        // Securely hash the password
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Every newly registered user gets USER role
        user.setRole(UserRole.USER);

        return userRepository.save(user);
    }

    // Get All Users - for Admin
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    // Get Logged-in User Profile
    public User getMyProfile(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));
    }

    // Update Logged-in User Profile
    public User updateMyProfile(
            String currentEmail,
            UserProfileUpdateRequest request) {

        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        String newEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        boolean emailChanged =
                !user.getEmail().equalsIgnoreCase(newEmail);

        if (emailChanged &&
                userRepository.findByEmail(newEmail).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already in use"
            );
        }

        user.setName(request.getName().trim());
        user.setEmail(newEmail);

        return userRepository.save(user);
    }

    // Delete User - for Admin
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        // Do not delete users who still have assigned tasks
        if (taskRepository.existsByUser_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete user while tasks are assigned"
            );
        }

        userRepository.delete(user);
    }

    // Login User
    public AuthResponse loginUser(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        if (user.getPassword() == null ||
                !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Generate JWT token
        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(token, "Bearer");
    }
}