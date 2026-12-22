package com.srikar_dev.ExamSchedulerResourceManager.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String,Object>> notFound(NoSuchElementException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("NOT_FOUND",ex.getMessage()));
    }
    @ExceptionHandler({IllegalArgumentException.class,IllegalStateException.class})
    public ResponseEntity<Map<String,Object>> badRequest(RuntimeException ex){
        return ResponseEntity.badRequest().body(error("BAD_REQUEST",ex.getMessage()));
    }
    private Map<String,Object> error(String code,String message){
        Map<String,Object> map=new LinkedHashMap<>();
        map.put("timestamp",Instant.now().toString()); map.put("code",code); map.put("message",message);
        return map;
    }
}
