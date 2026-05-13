package com.msdev.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Task{
    private final int id;
    private static final AtomicInteger nextId=new AtomicInteger(1);
    private String title;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private boolean isCompleted;
    private LocalDateTime reminder;
    private String assigneeEmail;
    private boolean reminderSent=false;

    public Task(String title, String description, LocalDate dueDate, Priority priority, LocalDateTime reminder, String assigneeEmail) {
        this.reminder = reminder;
        setAssigneeEmail(assigneeEmail);
        this.id=nextId.getAndIncrement();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isCompleted = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public LocalDateTime getReminder() {
        return reminder;
    }

    public void setReminder(LocalDateTime reminder) {
        this.reminder = reminder;
    }

    public String getAssigneeEmail() {
        return assigneeEmail;
    }

    public void setAssigneeEmail(String assigneeEmail) {
        if(validateEmail(assigneeEmail)) {
            this.assigneeEmail = assigneeEmail;
        }
    }

    public boolean isReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(boolean reminderSent) {
        this.reminderSent = reminderSent;
    }

    private boolean validateEmail(String assigneeEmail) {
        if(assigneeEmail==null||assigneeEmail.isEmpty()){
            throw new IllegalArgumentException("Email is required");
        }
        String regex="^[A-Za-z0-9._%=-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        var pattern = Pattern.compile(regex);
        var matcher = pattern.matcher(assigneeEmail);
        if(!matcher.matches()){
            throw new IllegalArgumentException("Email is not valid!!!");
        }
        return true;
    }

    @Override
    public String toString() {
        return "Task{" +
               "id=" + id +
               ", title='" + title + '\'' +
               ", description='" + description + '\'' +
               ", dueDate=" + dueDate +
               ", priority=" + priority +
               ", isCompleted=" + isCompleted +
               ", reminder=" + reminder +
               ", assigneeEmail='" + assigneeEmail + '\'' +
               '}';
    }
}

