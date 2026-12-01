package com.runquest.runquest_backend.exceptions;

public class EmailAlreadyExistsException extends RuntimeException{
    public EmailAlreadyExistsException (String message){
        super(message);
    }
}
