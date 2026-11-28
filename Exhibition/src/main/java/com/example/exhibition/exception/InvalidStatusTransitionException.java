package com.example.exhibition.exception;
// transtion exceptiop
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
