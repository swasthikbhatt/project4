package com.example.project4.service.impl;

import com.example.project4.entity.Student;
import com.example.project4.exception.StudentNotFoundException;
import com.example.project4.repository.StudentRepository;
import com.example.project4.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService
{
    public final StudentRepository studentRepository;

    @Autowired
    public StudentServiceImpl(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student createStudent(Student student)
    {
        return studentRepository.save(student);
    }

    @Override
    public Student getStudentById(Long id)
    {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
    }

    @Override
    public List<Student> getAllStudents()
    {
        return studentRepository.findAll();
    }
}