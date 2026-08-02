package com.msdev.dto;

import com.msdev.model.Priority;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Value
@Builder
public class TaskRequestDto {
    String title;
    String description;
    LocalDate dueDate;
    Priority priority;
    LocalDateTime reminder;
    String assigneeEmail;
}
