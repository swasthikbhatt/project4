package com.example.project4.service.impl;

import com.example.project4.aspect.LegacyProject;
import com.example.project4.aspect.RetryOperation;
import com.example.project4.dto.StudentRequestDTO;
import com.example.project4.dto.StudentResponseDTO;
import com.example.project4.entity.Student;
import com.example.project4.enums.StudentStatus;
import com.example.project4.exception.StudentNotFoundException;
import com.example.project4.repository.StudentRepository;
import com.example.project4.service.StudentService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService
{
    @PersistenceContext
    private EntityManager entityManager;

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

    // means that this method can be attempted up to three times if it fails with a retryable exception.
    @RetryOperation(maxAttempts = 3)
    @Override
    @Transactional(readOnly = true)
    public Student getStudentById(Long id)
    {
        // What happens? Only active students are considered when retrieving a student by ID.
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);
        try
        {
            return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Student getStudentByEmail(String email)
    {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);
        try
        {
            Optional<Student> student = studentRepository.findByEmail(email);
            if (student.isPresent()) return student.get();
            else return null; // way1 throw new StudentNotFoundException("Student not found with email: " + email);
            // way2 return null;
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudents()
    {
        // What happens? Only active students are considered when retrieving a student by ID.
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);
        try
        {
            return studentRepository.findAll();
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional
    public Student updateStudent(Long id, Student studentToSave)
    {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);
        try
        {
            Student existingStudent = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
            existingStudent.setFirstName(studentToSave.getFirstName());
            existingStudent.setLastName(studentToSave.getLastName());
            existingStudent.setEmail(studentToSave.getEmail());
            existingStudent.setAge(studentToSave.getAge());
            existingStudent.setGender(studentToSave.getGender());
            return studentRepository.save(existingStudent);
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional
    public Student updateStudentPassword(Long id, String password)
    {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);
        try
        {
            Student student = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
            student.setCollegePortalPassword(password);
            return studentRepository.save(student);
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional
    public void deleteStudent(Long id)
    {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", false);

        try
        {
            Student student = studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
            studentRepository.delete(student);
            /*
                    Boolean isDeleted = studentRepository.delete(student);
                    if(!isDeleted) throw new StudentNotFoundException("Student not found with ID: " + id);
            */
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllDeletedStudents()
    {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("studentEntitySoftDeleteFilter")
                .setParameter("isDeleted", true);
        try
        {
            return studentRepository.findAll();
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Student> getAllStudentsIncludingDeleted()
    {
        Session session = entityManager.unwrap(Session.class);
        session.disableFilter("studentEntitySoftDeleteFilter");
        try
        {
            return studentRepository.findAll();
        }
        finally
        {
            session.disableFilter("studentEntitySoftDeleteFilter");
        }
    }

    @Override
    @Transactional
    public StudentResponseDTO createStudentUsingDTO(StudentRequestDTO request)
    {
        Student student = Student.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .student_date_of_birth(request.student_date_of_birth())
                .gender(request.gender())
                .admissionDate(request.admissionDate())
                .expectedGraduationDate(request.expectedGraduationDate())
                .feeDueDate(request.feeDueDate())
                .age(request.age())
                .rollNumber(request.rollNumber())
                .email(request.email())
                .ssnNumber(request.ssnNumber())
                .totalMarksInAllSubjects(request.totalMarksInAllSubjects())
                .collegePortalPassword(request.collegePortalPassword())
                .studentBio(request.studentBio())
                .status(request.status())
                .statusOrdinal(request.statusOrdinal())
                .culturalActivitiesStatus(
                        request.culturalActivitiesStatus() != null
                                ? request.culturalActivitiesStatus()
                                : "ACTIVE"
                )
                .schoolFees(request.schoolFees())
                .consentForBloodDonation(request.consentForBloodDonation())
                .majorProjectTitle(request.majorProjectTitle())
                .ratingFromTeachers(request.ratingFromTeachers())
                .portfolioLink(request.portfolioLink())
                .resumeLink(request.resumeLink())
                .build();

        Student savedStudent = studentRepository.save(student);

        return new StudentResponseDTO(
                savedStudent.getId(),
                savedStudent.getFirstName(),
                savedStudent.getLastName(),
                savedStudent.getIsDeleted()
        );
    }

    public List<Student> getStudentsByStatus(StudentStatus status)
    {
        return studentRepository.findByStatus(status);
    }

    public LegacyProject legacyProjectInfo(LegacyProject legacyProject)
    {
        legacyProject.setName("Spec Utility");
        legacyProject.setExpired_year(2025);
        return legacyProject;
    }
}