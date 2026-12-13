package com.example.project4.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.List;

public class StudentMajorProjectTitleValidator implements ConstraintValidator<StudentMajorProjectTitleValidation, String> // ConstraintValidator<YourAnnotation, FieldType>.
{
    private static final List<String> PROJECT_TITLES = List.of("Quiz App", "MCQ Website", "Notification generator project");

    @Override
    public boolean isValid(String projectTitle, ConstraintValidatorContext context)
    {
        // Null and blank validation is handled by @NotBlank.
        if (projectTitle == null || projectTitle.isBlank()) return true;
        return PROJECT_TITLES.contains(projectTitle);
    }
}