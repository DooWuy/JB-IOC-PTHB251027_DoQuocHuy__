package com.example.exhibition.exception;
// ngoại lệ trùng
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
