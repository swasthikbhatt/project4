package com.example.project4.dto;

import com.example.project4.enums.Gender;
import com.example.project4.enums.StudentStatus;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StudentRequestDTO(

        @NotBlank(message = "First name is mandatory")
        @Size(min = 2, max = 50)
        @JsonProperty("first_name")
        @JsonAlias({"FIRST_NAME", "FirstName"})
        String firstName,

        @JsonProperty("last_name")
        @JsonAlias({"LAST_NAME", "LastName"})
        String lastName,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        @JsonProperty("date_of_birth")
        @JsonAlias({"DATE_OF_BIRTH", "DateOfBirth"})
        LocalDate student_date_of_birth,

        @NotNull(message = "Gender cannot be null")
        @JsonProperty("gender")
        Gender gender,

        @NotNull(message = "Admission date is required")
        @PastOrPresent(message = "Admission date cannot be in the future")
        @JsonProperty("admission_date")
        @JsonAlias({"ADMISSION_DATE", "AdmissionDate"})
        LocalDate admissionDate,

        @NotNull(message = "Expected graduation date is required")
        @Future(message = "Expected graduation must be in the future")
        @JsonProperty("expected_graduation_date")
        @JsonAlias({"EXPECTED_GRADUATION_DATE", "ExpectedGraduationDate"})
        LocalDate expectedGraduationDate,

        @FutureOrPresent(message = "Fee due date cannot be in the past")
        @JsonProperty("fee_due_date")
        LocalDate feeDueDate,

        @NotNull
        @Min(6)
        @Max(100)
        @JsonProperty("age")
        Integer age,

        @NotNull
        @Positive
        @JsonProperty("roll_number")
        Integer rollNumber,

        @NotBlank
        @Email
        @JsonProperty("email")
        String email,

        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z]{3}[0-9]{6}$",
                message = "SSN must contain 3 alphabets followed by 6 digits"
        )
        @JsonProperty("ssn_number")
        String ssnNumber,

        @NotNull
        @PositiveOrZero
        @JsonProperty("total_marks_in_all_subjects")
        Integer totalMarksInAllSubjects,

        @NotBlank
        @JsonProperty("college_portal_password")
        String collegePortalPassword,

        @JsonProperty("bio")
        String studentBio,

        @NotNull
        @JsonProperty("status")
        StudentStatus status,

        @NotNull
        @JsonProperty("status_ordinal")
        StudentStatus statusOrdinal,

        @JsonProperty("cultural_activities_status")
        String culturalActivitiesStatus,

        @DecimalMin("0.00")
        @PositiveOrZero
        @Digits(integer = 8, fraction = 2)
        @JsonProperty("school_fees")
        BigDecimal schoolFees,

        @NotNull
        @AssertTrue(message = "Consent for blood donation must be true")
        @JsonProperty("consent_for_blood_donation")
        Boolean consentForBloodDonation,

        @NotBlank
        @Size(min = 3, max = 100)
        @JsonProperty("major_project_title")
        String majorProjectTitle,

        @Min(1)
        @Max(5)
        @JsonProperty("rating_from_teachers")
        Integer ratingFromTeachers,

        @URL
        @Size(max = 2048)
        @JsonProperty("portfolio_link")
        String portfolioLink,

        @URL(protocol = "https")
        @Size(max = 2048)
        @JsonProperty("resume_link")
        String resumeLink
) {}