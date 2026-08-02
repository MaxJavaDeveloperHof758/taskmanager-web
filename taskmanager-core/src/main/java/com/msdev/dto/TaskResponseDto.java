package com.msdev.dto;

import com.msdev.model.Priority;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Value
@Builder
public class TaskResponseDto {
    int id;
    String title;
    String description;
    LocalDate dueDate;
    Priority priority;
    boolean isCompleted;
    LocalDateTime reminder;
    String assigneeEmail;
    boolean reminderSent;
}
