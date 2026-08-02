package com.msdev;

import com.msdev.dao.JdbcTaskRepository;
import com.msdev.dao.connection.DataSource;
import com.msdev.dto.TaskRequestDto;
import com.msdev.exception.TaskNotFoundException;
import com.msdev.exception.ValidationException;
import com.msdev.model.Priority;
import com.msdev.service.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class TaskServiceIntegrationTest {

    @Container
    private static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18.4")
                    .withCopyFileToContainer(MountableFile.forClasspathResource("init-db.sql"),
                            "/docker-entrypoint-initdb.d/");

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        JdbcTaskRepository jdbcTaskRepository = new JdbcTaskRepository(dataSource);
        taskService = new TaskService(jdbcTaskRepository);
    }

    @Test
    void shouldSaveTaskAndReturnGeneratedId() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        var taskResponseDto = taskService.createTask(taskRequestDto);
        var existingTask = taskService.getTaskById(taskResponseDto.getId());


        assertAll("checking the task creation",
                () -> assertNotEquals(0, taskResponseDto.getId()),
                () -> assertEquals(existingTask.getId(), taskResponseDto.getId()),
                () -> assertEquals(taskRequestDto.getTitle(), existingTask.getTitle()),
                () -> assertEquals(taskRequestDto.getDescription(), existingTask.getDescription()),
                () -> assertEquals(taskRequestDto.getReminder(), existingTask.getReminder()));
    }

    @Test
    void shouldFailCreationIfEmailInvalid() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("1234")
                .build();
        var validationException = assertThrows(ValidationException.class, () -> taskService.createTask(taskRequestDto));
        assertEquals("Email is not valid!!!", validationException.getMessage());

    }

    @Test
    void shouldFailIfTaskDoesNotExist() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        TaskRequestDto updateTaskDto = TaskRequestDto.builder()
                .title("New title")
                .description("New description")
                .dueDate(LocalDate.now())
                .priority(Priority.MEDIUM)
                .reminder(LocalDateTime.of(2026, 8, 1, 9, 0))
                .assigneeEmail("handsome@gmail.com")
                .build();

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(1000));
    }

    @Test
    void shouldUpdateTaskIfDataAndIdValid() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        TaskRequestDto updateTaskDto = TaskRequestDto.builder()
                .title("New title")
                .description("New description")
                .dueDate(LocalDate.now())
                .priority(Priority.MEDIUM)
                .reminder(LocalDateTime.of(2026, 8, 1, 9, 0))
                .assigneeEmail("handsome@gmail.com")
                .build();

        //Before updating task we should create it first

        var savedTask = taskService.createTask(taskRequestDto);

        var updatedTask = taskService.updateTask(updateTaskDto, savedTask.getId());

        assertAll("Checking for the right task update process",
                () -> assertEquals(savedTask.getId(), updatedTask.getId()),
                () -> assertEquals(updateTaskDto.getTitle(), updatedTask.getTitle()),
                () -> assertEquals(updateTaskDto.getDescription(), updatedTask.getDescription()));

    }

    @Test
    void shouldFailIfUpdatingNonExistingTask() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();


        TaskRequestDto updateTaskDto = TaskRequestDto.builder()
                .title("New title")
                .description("New description")
                .dueDate(LocalDate.now())
                .priority(Priority.MEDIUM)
                .reminder(LocalDateTime.of(2026, 8, 1, 9, 0))
                .assigneeEmail("handsome@gmail.com")
                .build();

        var savedTask = taskService.createTask(taskRequestDto);

        assertThrows(TaskNotFoundException.class, () -> taskService.updateTask(updateTaskDto, savedTask.getId() + 1));
    }

    @Test
    void shouldDeleteTaskIfValidId() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        var savedTask = taskService.createTask(taskRequestDto);

        assertAll("Checking if the delete process is correct",
                () -> assertTrue(taskService.deleteById(savedTask.getId())),
                () -> assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(savedTask.getId())));
    }


    @Test
    void shouldMarkTaskAsCompleted() {
        TaskRequestDto taskRequestDto = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        var savedTask = taskService.createTask(taskRequestDto);

        var completedTask = taskService.completeTask(savedTask.getId());

        assertAll("checking for the task to be completed",
                () -> assertTrue(completedTask),
                () -> assertTrue(taskService.getTaskById(savedTask.getId()).isCompleted()));
    }

    @Test
    void shouldReturnTasksList() {
        TaskRequestDto taskRequestDto1 = TaskRequestDto.builder()
                .title("Some title")
                .description("Some description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 14, 9, 0))
                .assigneeEmail("some_email@gmail.com")
                .build();

        TaskRequestDto taskRequestDto2 = TaskRequestDto.builder()
                .title("Another title")
                .description("Another description")
                .dueDate(LocalDate.now())
                .priority(Priority.HIGH)
                .reminder(LocalDateTime.of(2026, 7, 15, 10, 0))
                .assigneeEmail("another_email@gmail.com")
                .build();

        var savedTask1 = taskService.createTask(taskRequestDto1);
        var savedTask2 = taskService.createTask(taskRequestDto2);

        var allTasks = taskService.getAllTasks();


        assertAll("Checking for the right save process",
                () -> assertEquals(2, allTasks.size()),
                () -> assertNotEquals(savedTask1.getId(), savedTask2.getId()));
    }

    @AfterEach
    void clearDatabase() throws SQLException {
        try (var connection = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );
             var statement = connection.createStatement()) {
            String sql = """
                    DO $$\s
                    DECLARE\s
                    r RECORD;\s
                    BEGIN\s
                    FOR r IN (
                    SELECT tablename\s
                    FROM pg_tables\s
                    WHERE schemaname = 'public'
                   ) LOOP\s
                   EXECUTE 'TRUNCATE TABLE public.' || quote_ident(r.tablename) || ' RESTART IDENTITY CASCADE';\s
                   END LOOP;\s
                   END $$;                    
                    """;
            statement.execute(sql);
        }
    }
}
