package com.example.project4.controller;

import com.example.project4.entity.Student;
import com.example.project4.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("restControllerCustomBean")
@RequestMapping("/wisconsin-madison/students")
public class StudentController
{
    // Make sure this reference is final, so that no one can modify.
    public final StudentService studentService;

    @Autowired // Constructor injection of StudentService
    public StudentController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    // http://localhost:8081/wisconsin-madison/students/createStudent
    @PostMapping("/createStudent") // Here Received studnet in JSON format in request body and converted to Student object using Jackson library
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student)
    {
        Student studentObj = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED)   // status line: 201
                .body(studentObj); // response body
    }

    @GetMapping("/getStudentByIdUsingPathVariableWay1/{id}")
    public ResponseEntity<Student> getStudentByIdUsingPathVariableWay1(@PathVariable Long id)
    {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.status(HttpStatus.OK).body(student); // status line: 200
    }

    @GetMapping("/getStudentByIdUsingPathVariableWay2/{studentId}")
    public ResponseEntity<Student> getStudentByIdUsingPathVariableWay2(@PathVariable("studentId") Long id)
    {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student); // status line: 200
    }

    @GetMapping("/getAllStudents")
    public ResponseEntity<List<Student>> getAllStudents()
    {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.status(HttpStatus.OK).body(students); // status line: 200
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