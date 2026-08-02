package com.msdev.service;

import com.msdev.dao.JdbcTaskRepository;
import com.msdev.dto.TaskRequestDto;
import com.msdev.dto.TaskResponseDto;
import com.msdev.exception.TaskNotFoundException;
import com.msdev.exception.ValidationException;
import com.msdev.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TaskService {
    private final JdbcTaskRepository taskRepository;

    public TaskResponseDto createTask(TaskRequestDto taskRequestDto){
        validateTask(taskRequestDto);
        var entity = TaskMapper.fromDtoToEntity(taskRequestDto);
        var savedTask = taskRepository.save(entity);
        return TaskMapper.fromEntityToDto(savedTask);
    }
    public TaskResponseDto getTaskById(Integer id){
        var task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task with id " + id + " not found"));
        return TaskMapper.fromEntityToDto(task);
    }
    public List<TaskResponseDto> getAllTasks(){
        return taskRepository.findAll().stream()
                .map(TaskMapper::fromEntityToDto)
                .collect(Collectors.toList());
    }

    public TaskResponseDto updateTask(TaskRequestDto taskRequestDto, Integer id){
        validateTask(taskRequestDto);
        
        var existingTask = taskRepository.findById(id)
                .orElseThrow(()->new TaskNotFoundException("Task with id "+id+" doesn't exist"));
        
        var entity = TaskMapper.fromDtoToEntity(taskRequestDto);
        entity.setId(id);
        taskRepository.update(entity);
        return TaskMapper.fromEntityToDto(entity);
    }

    public boolean deleteById(Integer id) {
        var ifDeleteById = taskRepository.deleteById(id);
        if (!ifDeleteById) {
            throw new TaskNotFoundException("Task with id " + id + " doesn't exist");
        }
        return true;
    }

    public boolean completeTask(Integer id) {
        var completed = taskRepository.completeTask(id);
        if (!completed) {
            throw new TaskNotFoundException("Task with id " + id + " doesn't exist");
        }
        return true;
    }

    private void validateTask(TaskRequestDto dto) {
        if(dto.getTitle()==null||dto.getTitle().isBlank()){
            throw new ValidationException("The title is required");
        }
        if(dto.getDescription()==null||dto.getDescription().isEmpty()){
            throw new ValidationException("The description is required");
        }
        if(dto.getDueDate()==null){
            throw new ValidationException("Due date is required");
        }
        if(dto.getPriority()==null){
            throw new ValidationException("Select the priority for the task");
        }
        if(dto.getReminder()==null){
            throw new ValidationException("Reminder is required");
        }
        validateEmail(dto.getAssigneeEmail());
    }
    private void validateEmail(String email) {
        if(email==null||email.isBlank()){
            throw new ValidationException("Email is required");
        }
        String regex="^[A-Za-z0-9._%=-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if(!Pattern.matches(regex,email)){
            throw new ValidationException("Email is not valid!!!");
        }
    }
}
