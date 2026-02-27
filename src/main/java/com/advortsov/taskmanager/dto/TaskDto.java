package com.advortsov.taskmanager.dto;

import com.advortsov.taskmanager.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Task DTO")
public class TaskDto {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
    @Schema(example = "Implement CRUD operations")
    private String title;

    @Schema(example = "Create REST endpoints for Task entity")
    private String description;

    @Schema(example = "PENDING")
    private TaskStatus status;

    @Schema(example = "1")
    private Integer priority;

    @FutureOrPresent(message = "Due date must be in the present or future")
    @Schema(example = "2025-03-01T10:00:00")
    private LocalDateTime dueDate;

    @NotNull(message = "User ID is required")
    @Schema(example = "1")
    private Long userId;

    @Schema(example = "[1, 2, 3]")
    private Set<Long> categoryIds;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private UserDto user;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Set<CategoryDto> categories;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}