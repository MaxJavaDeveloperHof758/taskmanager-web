package com.msdev.exception;

public class ValidationException extends TaskManagerException {
    public ValidationException(){
        super();
    }
    public ValidationException(String message){
        super(message);
    }
    public ValidationException(String message, Throwable cause){
        super(message,cause);
    }
}
