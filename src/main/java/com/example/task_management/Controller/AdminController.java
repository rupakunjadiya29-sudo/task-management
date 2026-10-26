package com.example.task_management.controller;

import com.example.task_management.dto.TaskResponse;
import com.example.task_management.entity.User;
import com.example.task_management.service.TaskService;
import com.example.task_management.service.UserService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final TaskService taskService;

    public AdminController(
            UserService userService,
            TaskService taskService) {

        this.userService = userService;
        this.taskService = taskService;
    }

    // Get all users - Admin only
    @GetMapping("/users")
    public List<User> getAllUsers() {

        return userService.getAllUsers();
    }

    // Delete user - Admin only
    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        return "User deleted successfully";
    }

    // Get all tasks - Admin only
    @GetMapping("/tasks")
    public Page<TaskResponse> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return taskService.getAllTasksForAdmin(page, size);
    }
}