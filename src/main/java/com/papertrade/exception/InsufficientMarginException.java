package com.papertrade.exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientMarginException extends RuntimeException {
    public InsufficientMarginException(String message) { super(message); }
}
