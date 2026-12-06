package com.example.project4.validation;

import com.example.project4.entity.Student;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Period;

public class StudentAgeValidator implements ConstraintValidator<ValidStudentAge, Student>
{
    @Override
    public boolean isValid(Student student, ConstraintValidatorContext context)
    {
        if (student == null) return true;
        if (student.getStudent_date_of_birth() == null) return true;

        LocalDate today = LocalDate.now();
        int calculatedAge = Period.between(student.getStudent_date_of_birth(), today).getYears();
        boolean valid = student.getAge() == calculatedAge;

        if (!valid)
        {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Age must be " + calculatedAge + " based on the date of birth")
                    .addPropertyNode("age")
                    .addConstraintViolation();
        }
        return valid;
    }
}