package com.advortsov.taskmanager.service;

import com.advortsov.taskmanager.dto.TaskDto;
import com.advortsov.taskmanager.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TaskService {
    TaskDto createTask(TaskDto taskDto);

    TaskDto updateTask(Long id, TaskDto taskDto);

    TaskDto getTaskById(Long id);

    Page<TaskDto> getAllTasks(Pageable pageable);

    Page<TaskDto> getTasksWithFilters(Long userId, TaskStatus status, Long categoryId, Pageable pageable);

    void deleteTask(Long id);
}