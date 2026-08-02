package com.msdev;

import com.msdev.dao.JdbcTaskRepository;
import com.msdev.dto.TaskRequestDto;
import com.msdev.exception.TaskNotFoundException;
import com.msdev.exception.ValidationException;
import com.msdev.model.Priority;
import com.msdev.model.Task;
import com.msdev.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private JdbcTaskRepository mockRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldCreateNewTaskIfValidData() {

        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        Task task = Task.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .isCompleted(false)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        Task savedTaskWithId = Task.builder()
                .id(1)
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .isCompleted(false)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        Mockito.when(mockRepository.save(Mockito.any(Task.class))).thenReturn(savedTaskWithId);

        var taskResponseDto = taskService.createTask(taskRequestDto);

        assertEquals(taskRequestDto.getTitle(), taskResponseDto.getTitle());
        assertEquals(taskRequestDto.getDescription(), taskResponseDto.getDescription());
        assertEquals(taskRequestDto.getDueDate(), taskResponseDto.getDueDate());
        assertEquals(taskRequestDto.getPriority(), taskResponseDto.getPriority());
        assertThat(taskResponseDto.getReminder()).isEqualTo(taskRequestDto.getReminder());
        assertEquals(taskRequestDto.getAssigneeEmail(), taskResponseDto.getAssigneeEmail());

        verify(mockRepository, Mockito.times(1)).save(Mockito.any(Task.class));

    }

    @Test
    void shouldFailIfTitleIsNull() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title(null)
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        var validationException = assertThrows(ValidationException.class,
                () -> taskService.createTask(taskRequestDto));

        verify(mockRepository,Mockito.never()).save(Mockito.any(Task.class));

        assertEquals("The title is required", validationException.getMessage());
    }

    @Test
    void shouldReturnExistingTaskWithValidId() {
        int validId = 1;

        Task existingTask = Task.builder()
                .id(validId)
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .isCompleted(false)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        Mockito.when(mockRepository.findById(1)).thenReturn(Optional.ofNullable(existingTask));

        var taskResponseDto = taskService.getTaskById(validId);

        assertAll("verify task and response dto are equal",
                () -> assertNotNull(taskResponseDto),
                () -> assertThat(existingTask.getId()).isEqualTo(taskResponseDto.getId()),
                () -> assertThat(existingTask.getTitle()).isEqualTo(taskResponseDto.getTitle()));

    }

    @Test
    void shouldFailIfSuchTaskIdNotExists() {

        int notValidId = -5;

        when(mockRepository.findById(notValidId)).thenReturn(Optional.empty());

        var taskNotFoundException = assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(notValidId));

        assertEquals("Task with id -5 not found", taskNotFoundException.getMessage());
    }

}
