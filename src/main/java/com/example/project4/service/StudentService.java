package com.example.project4.service;

import com.example.project4.entity.Student;
import java.util.List;

public interface StudentService
{
    Student createStudent(Student student);
    Student getStudentById(Long id);
    List<Student> getAllStudents();
}