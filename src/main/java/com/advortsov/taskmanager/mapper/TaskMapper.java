package com.advortsov.taskmanager.mapper;

import com.advortsov.taskmanager.dto.TaskDto;
import com.advortsov.taskmanager.entity.Category;
import com.advortsov.taskmanager.entity.Task;
import java.util.Collections;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskMapper {

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    public TaskDto toDto(Task task) {
        if (task == null) {
            return null;
        }

        TaskDto.TaskDtoBuilder builder = TaskDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .userId(task.getUser() != null ? task.getUser().getId() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt());

        if (task.getUser() != null) {
            builder.user(userMapper.toDto(task.getUser()));
        }

        if (task.getCategories() != null && !task.getCategories().isEmpty()) {
            builder.categories(task.getCategories().stream()
                    .map(categoryMapper::toDto)
                    .collect(Collectors.toSet()));
            builder.categoryIds(task.getCategories().stream()
                    .map(Category::getId)
                    .collect(Collectors.toSet()));
        } else {
            builder.categories(Collections.emptySet());
            builder.categoryIds(Collections.emptySet());
        }

        return builder.build();
    }

    public Task toEntity(TaskDto taskDto) {
        if (taskDto == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus());
        task.setPriority(taskDto.getPriority());
        task.setDueDate(taskDto.getDueDate());

        return task;
    }

    public Task toEntityWithId(Long id, TaskDto taskDto) {
        if (taskDto == null) {
            return null;
        }

        Task task = new Task();
        task.setId(id);
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus());
        task.setPriority(taskDto.getPriority());
        task.setDueDate(taskDto.getDueDate());

        return task;
    }

    public void updateEntityFromDto(TaskDto taskDto, Task task) {
        if (taskDto == null || task == null) {
            return;
        }

        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus());
        task.setPriority(taskDto.getPriority());
        task.setDueDate(taskDto.getDueDate());
    }
}