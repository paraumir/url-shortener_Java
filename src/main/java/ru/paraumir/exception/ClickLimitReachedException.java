package ru.paraumir.exception;

public class ClickLimitReachedException extends RuntimeException {
    public ClickLimitReachedException(String message) {
        super(message);
    }
}