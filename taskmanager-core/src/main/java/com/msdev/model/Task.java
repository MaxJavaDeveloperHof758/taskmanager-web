package com.msdev.model;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class Task{
    private int id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private boolean isCompleted;
    private LocalDateTime reminder;
    private String assigneeEmail;
    private boolean reminderSent=false;

    public Task(String title, String description, LocalDate dueDate, Priority priority, LocalDateTime reminder, String assigneeEmail) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isCompleted = false;
        this.reminder = reminder;
        setAssigneeEmail(assigneeEmail);
    }
}

