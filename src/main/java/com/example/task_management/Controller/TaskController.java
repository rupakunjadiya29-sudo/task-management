package com.example.task_management.controller;

import com.example.task_management.dto.TaskRequest;
import com.example.task_management.dto.TaskResponse;
import com.example.task_management.dto.TaskUpdateRequest;
import com.example.task_management.entity.TaskPriority;
import com.example.task_management.entity.TaskStatus;
import com.example.task_management.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Create Task
    @PostMapping
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {

        return taskService.createTask(
                request,
                authentication.getName()
        );
    }

    // Get logged-in user's Tasks
    @GetMapping
    public Page<TaskResponse> getAllTasks(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return taskService.getAllTasks(
                authentication.getName(),
                page,
                size
        );
    }

    // Get one Task
    @GetMapping("/{id}")
    public TaskResponse getTaskById(
            @PathVariable Long id,
            Authentication authentication) {

        return taskService.getTaskById(
                id,
                authentication.getName()
        );
    }

    // Update Task
    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request,
            Authentication authentication) {

        return taskService.updateTask(
                id,
                request,
                authentication.getName()
        );
    }

    // Delete Task
    @DeleteMapping("/{id}")
    public String deleteTask(
            @PathVariable Long id,
            Authentication authentication) {

        taskService.deleteTask(
                id,
                authentication.getName()
        );

        return "Task deleted successfully";
    }

    // Update only Task Status
    @PatchMapping("/{id}/status")
    public TaskResponse updateTaskStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus status,
            Authentication authentication) {

        return taskService.updateTaskStatus(
                id,
                status,
                authentication.getName()
        );
    }

    // Search logged-in user's Tasks
    @GetMapping("/search")
    public List<TaskResponse> searchTasks(
            @RequestParam String title,
            Authentication authentication) {

        return taskService.searchTasks(
                title,
                authentication.getName()
        );
    }

    // Filter logged-in user's Tasks
    @GetMapping("/filter")
    public List<TaskResponse> filterTasks(
            @RequestParam TaskStatus status,
            @RequestParam TaskPriority priority,
            Authentication authentication) {

        return taskService.filterTasks(
                status,
                priority,
                authentication.getName()
        );
    }

    // Search + Filter + Pagination for logged-in user
    @GetMapping("/search-filter")
    public Page<TaskResponse> searchAndFilter(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Authentication authentication) {

        return taskService.searchUserTasks(
                authentication.getName(),
                title,
                status,
                priority,
                page,
                size
        );
    }
}