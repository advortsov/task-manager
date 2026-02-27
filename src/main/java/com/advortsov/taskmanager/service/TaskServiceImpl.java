package com.advortsov.taskmanager.service;

import com.advortsov.taskmanager.dto.TaskDto;
import com.advortsov.taskmanager.dto.TaskEventDto;
import com.advortsov.taskmanager.entity.Category;
import com.advortsov.taskmanager.entity.Task;
import com.advortsov.taskmanager.entity.User;
import com.advortsov.taskmanager.enums.TaskStatus;
import com.advortsov.taskmanager.exception.ResourceNotFoundException;
import com.advortsov.taskmanager.mapper.TaskMapper;
import com.advortsov.taskmanager.repository.CategoryRepository;
import com.advortsov.taskmanager.repository.TaskRepository;
import com.advortsov.taskmanager.repository.UserRepository;
import com.advortsov.taskmanager.service.kafka.TaskEventProducer;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TaskMapper taskMapper;
    private final TaskEventProducer taskEventProducer;

    @Override
    @Transactional
    public TaskDto createTask(TaskDto taskDto) {
        log.debug("Creating new task with title: {}", taskDto.getTitle());

        // Validate due date
        if (taskDto.getDueDate() != null && taskDto.getDueDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Due date cannot be in the past");
        }

        // Get user
        User user = userRepository.findById(taskDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDto.getUserId()));

        // Create task from DTO
        Task task = taskMapper.toEntity(taskDto);
        task.setUser(user);

        // Add categories if any
        if (taskDto.getCategoryIds() != null && !taskDto.getCategoryIds().isEmpty()) {
            Set<Category> categories = new HashSet<>(categoryRepository.findAllById(taskDto.getCategoryIds()));
            if (categories.size() != taskDto.getCategoryIds().size()) {
                throw new IllegalArgumentException("Some categories not found");
            }
            task.setCategories(categories);
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task created successfully with id: {}", savedTask.getId());

        // Send Kafka event
        TaskEventDto event = TaskEventDto.builder()
                .taskId(savedTask.getId())
                .title(savedTask.getTitle())
                .status(savedTask.getStatus())
                .userId(savedTask.getUser().getId())
                .categoryIds(savedTask.getCategories().stream().map(Category::getId).collect(Collectors.toSet()))
                .eventType("TASK_CREATED")
                .timestamp(LocalDateTime.now())
                .build();

        taskEventProducer.sendTaskEvent(event);

        return taskMapper.toDto(savedTask);
    }

    @Override
    @Transactional
    public TaskDto updateTask(Long id, TaskDto taskDto) {
        log.debug("Updating task with id: {}", id);

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        // Validate due date
        if (taskDto.getDueDate() != null && taskDto.getDueDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Due date cannot be in the past");
        }

        // Update task fields using mapper
        taskMapper.updateEntityFromDto(taskDto, task);

        // Update user if changed
        if (!task.getUser().getId().equals(taskDto.getUserId())) {
            User newUser = userRepository.findById(taskDto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + taskDto.getUserId()));
            task.setUser(newUser);
        }

        // Update categories
        if (taskDto.getCategoryIds() != null) {
            Set<Category> categories = new HashSet<>(categoryRepository.findAllById(taskDto.getCategoryIds()));
            if (categories.size() != taskDto.getCategoryIds().size()) {
                throw new IllegalArgumentException("Some categories not found");
            }
            task.setCategories(categories);
        }

        Task updatedTask = taskRepository.save(task);
        log.info("Task updated successfully with id: {}", id);

        // Send Kafka event
        TaskEventDto event = TaskEventDto.builder()
                .taskId(updatedTask.getId())
                .title(updatedTask.getTitle())
                .status(updatedTask.getStatus())
                .userId(updatedTask.getUser().getId())
                .categoryIds(updatedTask.getCategories().stream().map(Category::getId).collect(Collectors.toSet()))
                .eventType("TASK_UPDATED")
                .timestamp(LocalDateTime.now())
                .build();

        taskEventProducer.sendTaskEvent(event);

        return taskMapper.toDto(updatedTask);
    }

    @Override
    public TaskDto getTaskById(Long id) {
        log.debug("Fetching task with id: {}", id);

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        return taskMapper.toDto(task);
    }

    @Override
    public Page<TaskDto> getAllTasks(Pageable pageable) {
        log.debug("Fetching all tasks, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        return taskRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(taskMapper::toDto);
    }

    @Override
    public Page<TaskDto> getTasksWithFilters(Long userId, TaskStatus status, Long categoryId, Pageable pageable) {
        log.debug("Fetching tasks with filters - userId: {}, status: {}, categoryId: {}", userId, status, categoryId);

        return taskRepository.findWithFilters(userId, status, categoryId, pageable)
                .map(taskMapper::toDto);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        log.debug("Deleting task with id: {}", id);

        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }

        taskRepository.deleteById(id);
        log.info("Task deleted successfully with id: {}", id);
    }
}