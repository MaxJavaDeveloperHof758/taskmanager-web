package com.msdev.dao;

import com.msdev.dao.connection.DataSource;
import com.msdev.model.Priority;
import com.msdev.model.Task;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JdbcTaskRepository implements TaskRepository{

    private final DataSource dataSource;

    public JdbcTaskRepository(DataSource dataSource){
        this.dataSource = dataSource;
    }

    private static final String SQL_INSERT_TASK= """
            INSERT INTO public.tasks(title, description, duedate, priority, reminder, assignee_email)
            VALUES (?,?,?,?,?,?)
            """;
    private static final String SQL_FIND_BY_ID= """
            SELECT id, title,description,duedate,priority,is_completed,reminder,assignee_email,reminder_sent
            FROM public.tasks
            WHERE id=?
            """;

    private static final String SQL_FIND_ALL= """
            SELECT id, title,description,duedate,priority,is_completed,reminder,assignee_email,reminder_sent
            FROM public.tasks
            """;

    private static final String SQL_UPDATE_TASK= """
            UPDATE public.tasks
            SET title=?,description=?,duedate=?,priority=?,is_completed=?,reminder=?,assignee_email=?,reminder_sent=?
            WHERE id=?
            """;

    private static final String SQL_UPDATE_TASK_STATUS= """
            UPDATE public.tasks
            SET is_completed=true
            WHERE id=?
            """;

    private static final String SQL_DELETE_BY_ID= """
            DELETE FROM public.tasks
            WHERE id=?
            """;


    @Override
    public Task save(Task task) {
        if(task==null){
            throw new IllegalArgumentException("task is null");
        }
        try (var connection = dataSource.getConnection();
            var preparedStatement = connection.prepareStatement(SQL_INSERT_TASK, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1,task.getTitle());
            preparedStatement.setString(2,task.getDescription());
            preparedStatement.setObject(3,task.getDueDate());
            preparedStatement.setString(4,task.getPriority().name());
            preparedStatement.setObject(5,task.getReminder());
            preparedStatement.setString(6,task.getAssigneeEmail());

            preparedStatement.executeUpdate();

            var generatedKeys = preparedStatement.getGeneratedKeys();
            if(generatedKeys.next()){
                var generatedId = generatedKeys.getInt("id");
                task.setId(generatedId);
            }
            return task;
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Optional<Task> findById(Integer id) {
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(SQL_FIND_BY_ID)) {
            preparedStatement.setInt(1,id);
            var resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                var task = buildTask(resultSet);
                return Optional.of(task);
            }
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
        return Optional.empty();
    }

    private Task buildTask(ResultSet resultSet) throws SQLException {

        var resultSetTimestamp = resultSet.getTimestamp("reminder");
        var localDateTime = resultSetTimestamp != null ? resultSetTimestamp.toLocalDateTime() : null;
        return new Task(
                resultSet.getObject("id", Integer.class),
                resultSet.getObject("title", String.class),
                resultSet.getObject("description", String.class),
                resultSet.getObject("dueDate", LocalDate.class),
                Priority.valueOf(resultSet.getString("priority")),
                resultSet.getObject("is_completed", Boolean.class),
                localDateTime,
                resultSet.getObject("assignee_email", String.class),
                resultSet.getObject("reminder_sent", Boolean.class)
        );
    }

    @Override
    public List<Task> findAll() {
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(SQL_FIND_ALL)) {
            var resultSet = preparedStatement.executeQuery();
            List<Task> tasks=new ArrayList<>();
            while(resultSet.next()){
                tasks.add(buildTask(resultSet));
            }
            return tasks;
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public boolean update(Task task) {

        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(SQL_UPDATE_TASK)) {

            preparedStatement.setString(1,task.getTitle());
            preparedStatement.setString(2,task.getDescription());
            preparedStatement.setTimestamp(3,Timestamp.valueOf(task.getDueDate().atStartOfDay()));
            preparedStatement.setString(4,task.getPriority().name());
            preparedStatement.setBoolean(5,task.isCompleted());
            preparedStatement.setTimestamp(6,Timestamp.valueOf(task.getReminder()));
            preparedStatement.setString(7,task.getAssigneeEmail());
            preparedStatement.setBoolean(8,task.isReminderSent());
            preparedStatement.setInt(9,task.getId());
            var updatedResult = preparedStatement.executeUpdate();
            return updatedResult>0;
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(SQL_DELETE_BY_ID)) {
            preparedStatement.setInt(1,id);
            var deleteResult = preparedStatement.executeUpdate();
            return deleteResult>0;
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public boolean completeTask(Integer id) {
        try (var connection = dataSource.getConnection();
             var preparedStatement = connection.prepareStatement(SQL_UPDATE_TASK_STATUS)) {
            preparedStatement.setInt(1,id);
            var updateResult = preparedStatement.executeUpdate();
            return updateResult>0;
        }catch (SQLException ex){
            throw new RuntimeException(ex);
        }
    }
}
