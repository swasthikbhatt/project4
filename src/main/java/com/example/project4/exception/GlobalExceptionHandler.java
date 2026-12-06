package com.example.project4.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(StudentNotFoundException.class) // This tells Spring: When a StudentNotFoundException occurs, execute this method.
    public ResponseEntity<Map<String, String>> handleStudentNotFoundException(StudentNotFoundException exception)
    {
        Map<String, String> errorResponse = Map.of("error", "Student Not Found", "message", exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // status line: 404
                .body(errorResponse);
    }

    @ExceptionHandler(ParentNotFoundException.class) // This tells Spring: When a ParentNotFoundException occurs, execute this method.
    public ResponseEntity<Map<String, String>> handleParentNotFoundException(ParentNotFoundException exception)
    {
        Map<String, String> errorResponse = Map.of("error", "Parent Not Found", "message", exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // status line: 404
                .body(errorResponse);
    }
}