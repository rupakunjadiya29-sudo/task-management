package com.example.task_management.repository;

import com.example.task_management.entity.Task;
import com.example.task_management.entity.TaskPriority;
import com.example.task_management.entity.TaskStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Search tasks by title
    List<Task> findByTitleContainingIgnoreCase(String title);

    // Filter tasks by status and priority
    List<Task> findByStatusAndPriority(
            TaskStatus status,
            TaskPriority priority
    );

    // Find tasks by user ID
    List<Task> findByUser_Id(Long userId);

    // Search a particular user's tasks
    List<Task> findByUser_IdAndTitleContainingIgnoreCase(
            Long userId,
            String title
    );

    // Filter a particular user's tasks
    List<Task> findByUser_IdAndStatusAndPriority(
            Long userId,
            TaskStatus status,
            TaskPriority priority
    );

    // Check whether a user has assigned tasks
    boolean existsByUser_Id(Long userId);

    // Pagination for a particular user's tasks
    Page<Task> findByUser_Id(Long userId, Pageable pageable);

    // Search, filter and pagination without user restriction
    @Query("""
            SELECT t FROM Task t
            WHERE (:title IS NULL OR
                   LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%')))
            AND (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            """)
    Page<Task> searchAndFilter(
            @Param("title") String title,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            Pageable pageable
    );

    // Search, filter and pagination for a particular user
    @Query("""
            SELECT t FROM Task t
            WHERE t.user.id = :userId
            AND (:title IS NULL OR
                 LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%')))
            AND (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            """)
    Page<Task> searchUserTasks(
            @Param("userId") Long userId,
            @Param("title") String title,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            Pageable pageable
    );
}