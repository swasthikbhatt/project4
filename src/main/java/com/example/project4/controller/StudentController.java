package com.example.project4.controller;

import com.example.project4.entity.Student;
import com.example.project4.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("restControllerCustomBean")
@RequestMapping("/wisoconsin-madison/students")
public class StudentController
{
    // Make sure this reference is final, so that no one can modify.
    public final StudentService studentService;

    @Autowired // Constructor injection of StudentService
    public StudentController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    @PostMapping("/createStudent") // Here Received studnet in JSON format in request body and converted to Student object using Jackson library
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student)
    {
        Student studentObj = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED)   // status line: 201
                .body(studentObj); // response body
    }

    @GetMapping("/getStudent")
    public void getStudent()
    {
        System.out.println("Student retrieved successfully!");
    }

    @GetMapping("/getAllStudents")
    public void getAllStudents()
    {
        System.out.println("All students retrieved successfully!");
    }

    @PutMapping("/updateStudent")
    public void updateStudent()
    {
        System.out.println("Student updated successfully!");
    }

    @PutMapping("/updateStudentPassword")
    public void updateStudentPassword()
    {
        System.out.println("Student password updated successfully!");
    }

    @DeleteMapping("/deleteStudent")
    public void deleteStudent()
    {
        System.out.println("Student deleted successfully!");
    }
}