package com.papertrade.exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidLotSizeException extends RuntimeException {
    public InvalidLotSizeException(String message) { super(message); }
}
