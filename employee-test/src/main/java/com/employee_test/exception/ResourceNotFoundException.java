package com.employee_test.exception;
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {super((message));}

    public ResourceNotFoundException(String message, Throwable causes) {
        super(message,causes);
    }
}