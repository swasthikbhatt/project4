package com.example.project4.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice // Internally it will use @ResponseBody so always return ResponseEntity if u write return "not found" it will try to find a view/html file named not found.html so it will give error view not found, so for views use @ControllerAdvice.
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

    /** Handle @Valid / @Validated validation failures
     * In Spring Boot applications, when you use the @Valid annotation to validate incoming request bodies (typically in a @RestController),
     * the framework automatically throws a MethodArgumentNotValidException if validation fails.
     * This exception contains all the validation errors triggered by the request.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationException(MethodArgumentNotValidException ex)
    {

        Map<String, List<String>> errors = new HashMap<>();

        /* Field-level errors like
           @NotBlank(message = "First name cannot be blank")
           private String firstName;

           @Email(message = "Invalid email address")
           private String email;
         */
        List<String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        /* Object-level errors like
            @AssertTrue(message = "Graduation date must be after admission date")
            public boolean isGraduationAfterAdmission()
            {
                if (admissionDate == null || expectedGraduationDate == null) return true;
                return expectedGraduationDate.isAfter(admissionDate);
            }
        */
        List<String> objectErrors = ex.getBindingResult()
                .getGlobalErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .toList();

        errors.put("fieldErrors", fieldErrors);
        errors.put("objectErrors", objectErrors);
        return ResponseEntity.badRequest().body(errors);
    }

    // Should you handle RuntimeException? Yes, optionally. This catches unhandled runtime exceptions, such as unexpected NullPointerException or IllegalStateException.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex)
    {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Something went wrong");
    }

    // You can add a final fallback:This catches other unhandled exceptions.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception ex)
    {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Internal server error");
    }
}