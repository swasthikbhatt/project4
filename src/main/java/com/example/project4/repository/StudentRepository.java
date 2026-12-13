package com.example.project4.repository;

import com.example.project4.entity.Student;
import com.example.project4.enums.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long>
{
    Optional<Student> findByEmail(String email);
    List<Student> findByStatus(StudentStatus status);
}