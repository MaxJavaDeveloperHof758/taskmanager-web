package com.msdev.exception;

public abstract class TaskManagerException extends RuntimeException{
    public TaskManagerException(){
        super();
    }
    public TaskManagerException(String message){
        super(message);
    }
    public TaskManagerException(String message, Throwable cause){
        super(message,cause);
    }
}
