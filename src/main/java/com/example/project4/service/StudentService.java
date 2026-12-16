package com.example.project4.service;

import com.example.project4.aspect.LegacyProject;
import com.example.project4.dto.StudentRequestDTO;
import com.example.project4.dto.StudentResponseDTO;
import com.example.project4.entity.Student;
import com.example.project4.enums.StudentStatus;

import java.util.List;

public interface StudentService
{
    Student createStudent(Student student);
    Student getStudentById(Long id);
    Student getStudentByEmail(String email);
    List<Student> getAllStudents();
    Student updateStudent(Long id, Student studentToUpdate);
    Student updateStudentPassword(Long id, String newPassword);
    void deleteStudent(Long id);
    public List<Student> getAllDeletedStudents();
    public List<Student> getAllStudentsIncludingDeleted();
    StudentResponseDTO createStudentUsingDTO(StudentRequestDTO request);
    List<Student> getStudentsByStatus(StudentStatus status);
    LegacyProject legacyProjectInfo(LegacyProject legacyProject);
}