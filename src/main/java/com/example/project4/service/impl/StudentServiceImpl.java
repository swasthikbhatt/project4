package com.example.project4.service.impl;

import com.example.project4.entity.Student;
import com.example.project4.exception.StudentNotFoundException;
import com.example.project4.repository.StudentRepository;
import com.example.project4.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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

    @Override
    public Student getStudentByEmail(String email)
    {
        Optional<Student> student = studentRepository.findByEmail(email);
        if(student.isPresent())
            return student.get();
        else
            // way1 throw new StudentNotFoundException("Student not found with email: " + email);
            // way2 return null;
            return null;
    }

    @Override
    @Transactional
    public Student updateStudent(Long id, Student studentToSave)
    {
        Student existingStudent = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
        existingStudent.setFirstName(studentToSave.getFirstName());
        existingStudent.setLastName(studentToSave.getLastName());
        existingStudent.setEmail(studentToSave.getEmail());
        existingStudent.setAge(studentToSave.getAge());
        existingStudent.setGender(studentToSave.getGender());
        return studentRepository.save(existingStudent);
    }

    @Override
    @Transactional
    public Student updateStudentPassword(Long id, String password)
    {
        Student student = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
        student.setCollegePortalPassword(password);
        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id)
    {
        Student student = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
        studentRepository.delete(student);
        /*
                Boolean isDeleted = studentRepository.delete(student);
                if(!isDeleted) throw new StudentNotFoundException("Student not found with ID: " + id);
        */
    }
}