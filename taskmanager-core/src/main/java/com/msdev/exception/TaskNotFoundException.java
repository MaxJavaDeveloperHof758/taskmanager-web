package com.msdev.exception;

public class TaskNotFoundException extends TaskManagerException{
    public TaskNotFoundException(){
        super();
    }
    public TaskNotFoundException(String message){
        super(message);
    }
    public TaskNotFoundException(String message, Throwable cause){
        super(message,cause);
    }
}
