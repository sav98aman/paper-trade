package com.papertrade.exception;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
@Slf4j @RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(InsufficientMarginException.class)
    public ResponseEntity<Map<String,Object>> margin(InsufficientMarginException e){ return err(HttpStatus.BAD_REQUEST,e.getMessage()); }
    @ExceptionHandler(InvalidLotSizeException.class)
    public ResponseEntity<Map<String,Object>> lot(InvalidLotSizeException e){ return err(HttpStatus.BAD_REQUEST,e.getMessage()); }
    @ExceptionHandler(InstrumentNotFoundException.class)
    public ResponseEntity<Map<String,Object>> inst(InstrumentNotFoundException e){ return err(HttpStatus.NOT_FOUND,e.getMessage()); }
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String,Object>> order(OrderNotFoundException e){ return err(HttpStatus.NOT_FOUND,e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> valid(MethodArgumentNotValidException e){
        String msg=e.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).collect(Collectors.joining(", "));
        return err(HttpStatus.BAD_REQUEST,msg);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> generic(Exception e){ log.error("Unexpected",e); return err(HttpStatus.INTERNAL_SERVER_ERROR,"Internal error"); }
    private ResponseEntity<Map<String,Object>> err(HttpStatus s,String m){
        return ResponseEntity.status(s).body(Map.of("status",s.value(),"error",m,"timestamp",LocalDateTime.now().toString()));
    }
}
