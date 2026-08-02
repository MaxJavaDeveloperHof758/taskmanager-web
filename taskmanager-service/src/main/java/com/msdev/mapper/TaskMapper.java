package com.msdev.mapper;

import com.msdev.dto.TaskRequestDto;
import com.msdev.dto.TaskResponseDto;
import com.msdev.model.Task;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TaskMapper {

    public TaskResponseDto fromEntityToDto(Task task){
        return TaskResponseDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .dueDate(task.getDueDate())
                .priority(task.getPriority())
                .isCompleted(task.isCompleted())
                .reminder(task.getReminder())
                .assigneeEmail(task.getAssigneeEmail())
                .reminderSent(task.isReminderSent())
                .build();
    }

    public Task fromDtoToEntity(TaskRequestDto taskRequestDto){
        return Task.builder()
                .title(taskRequestDto.getTitle())
                .description(taskRequestDto.getDescription())
                .dueDate(taskRequestDto.getDueDate())
                .priority(taskRequestDto.getPriority())
                .reminder(taskRequestDto.getReminder())
                .assigneeEmail(taskRequestDto.getAssigneeEmail())
                .build();
    }

}
