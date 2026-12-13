package com.example.project4.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = StudentMajorProjectTitleValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface StudentMajorProjectTitleValidation
{
    String message() default "Major project title must be Quiz App, MCQ Website, or Notification generator project.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}