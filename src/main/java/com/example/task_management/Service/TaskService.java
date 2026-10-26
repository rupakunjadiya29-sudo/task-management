package com.example.task_management.service;

import com.example.task_management.dto.TaskRequest;
import com.example.task_management.dto.TaskResponse;
import com.example.task_management.dto.TaskUpdateRequest;
import com.example.task_management.entity.Task;
import com.example.task_management.entity.TaskPriority;
import com.example.task_management.entity.TaskStatus;
import com.example.task_management.entity.User;
import com.example.task_management.exception.TaskNotFoundException;
import com.example.task_management.exception.UserNotFoundException;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Create Task for logged-in User
    public TaskResponse createTask(
            TaskRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(TaskStatus.PENDING);
        task.setUser(user);

        Task savedTask = taskRepository.save(task);

        return convertToResponse(savedTask);
    }

    // Get logged-in User's Tasks with Pagination
    public Page<TaskResponse> getAllTasks(
            String email,
            int page,
            int size) {

        validatePage(page, size);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Page<Task> taskPage = taskRepository.findByUser_Id(
                user.getId(),
                PageRequest.of(page, size)
        );

        return taskPage.map(this::convertToResponse);
    }

    // Search logged-in User's Tasks
    public List<TaskResponse> searchTasks(
            String title,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        return taskRepository
                .findByUser_IdAndTitleContainingIgnoreCase(
                        user.getId(),
                        title
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Filter logged-in User's Tasks
    public List<TaskResponse> filterTasks(
            TaskStatus status,
            TaskPriority priority,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        return taskRepository
                .findByUser_IdAndStatusAndPriority(
                        user.getId(),
                        status,
                        priority
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get one Task with Ownership Check
    public TaskResponse getTaskById(
            Long id,
            String email) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException("Task not found"));

        checkTaskOwnership(task, email);

        return convertToResponse(task);
    }

    // Update Task with Ownership Check
    public TaskResponse updateTask(
            Long id,
            TaskUpdateRequest request,
            String email) {

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException("Task not found"));

        checkTaskOwnership(existingTask, email);

        existingTask.setTitle(request.getTitle());
        existingTask.setDescription(request.getDescription());
        existingTask.setStatus(request.getStatus());
        existingTask.setPriority(request.getPriority());

        Task updatedTask = taskRepository.save(existingTask);

        return convertToResponse(updatedTask);
    }

    // Update Task Status with Ownership Check
    public TaskResponse updateTaskStatus(
            Long id,
            TaskStatus status,
            String email) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException("Task not found"));

        checkTaskOwnership(task, email);

        task.setStatus(status);

        Task updatedTask = taskRepository.save(task);

        return convertToResponse(updatedTask);
    }

    // Delete Task with Ownership Check
    public void deleteTask(
            Long id,
            String email) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new TaskNotFoundException("Task not found"));

        checkTaskOwnership(task, email);

        taskRepository.delete(task);
    }

    // Search + Filter + Pagination for logged-in User
    public Page<TaskResponse> searchUserTasks(
            String email,
            String title,
            TaskStatus status,
            TaskPriority priority,
            int page,
            int size) {

        validatePage(page, size);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Page<Task> taskPage = taskRepository.searchUserTasks(
                user.getId(),
                title,
                status,
                priority,
                PageRequest.of(page, size)
        );

        return taskPage.map(this::convertToResponse);
    }

    // Check whether the Task belongs to the logged-in User
    private void checkTaskOwnership(
            Task task,
            String email) {

        if (task.getUser() == null ||
                !email.equalsIgnoreCase(
                        task.getUser().getEmail())) {

            throw new TaskNotFoundException("Task not found");
        }
    }

    // Validate Pagination
    private void validatePage(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }
    }

    // Convert Task Entity to TaskResponse DTO
    private TaskResponse convertToResponse(Task task) {

        Long userId = task.getUser() != null
                ? task.getUser().getId()
                : null;

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                userId
        );
    }
    // Get all tasks - Admin only
    public Page<TaskResponse> getAllTasksForAdmin(
            int page,
            int size) {

        validatePage(page, size);

        Page<Task> taskPage = taskRepository.findAll(
                PageRequest.of(page, size)
        );

        return taskPage.map(this::convertToResponse);
    }
}