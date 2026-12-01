package com.example.project4.service.impl;

import com.example.project4.entity.Student;
import com.example.project4.repository.StudentRepository;
import com.example.project4.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}