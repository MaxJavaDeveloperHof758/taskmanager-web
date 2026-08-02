package com.msdev.dao;

import com.msdev.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);
   Optional<Task> findById(Integer id);
   List<Task> findAll();
   boolean update(Task task);
   boolean deleteById(Integer id);
   boolean completeTask(Integer id);
}
