package com.gocart.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
