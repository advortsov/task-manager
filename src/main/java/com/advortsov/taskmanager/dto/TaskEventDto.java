package com.advortsov.taskmanager.dto;

import com.advortsov.taskmanager.enums.TaskStatus;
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
public class TaskEventDto {
    private Long taskId;
    private String title;
    private TaskStatus status;
    private Long userId;
    private Set<Long> categoryIds;
    private String eventType;
    private LocalDateTime timestamp;
}