package com.msdev.service;

import com.msdev.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskService {
    Task createTask(Task task);
    Optional<Task> getTaskById(Integer id);
    List<Task> getAllTasks();
    Task updateTask(Task task);
    boolean deleteTask(Integer id);
    boolean completeTask(Integer id);
}
