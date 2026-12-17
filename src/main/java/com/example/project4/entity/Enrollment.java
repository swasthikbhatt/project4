package com.example.project4.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import java.time.LocalDate;

@Entity(name = "EnrollmentEntity")
@Table(name = "enrollments_info")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString
public class Enrollment
{
    // In SQL, every column that is part of a primary key must be NOT NULL. The database enforces this automatically, because a primary key has to uniquely identify each row, and NULL can't be compared to anything, so it can't be used to identify a row.
    // So for a composite primary key made of (student_id, course_id), both columns must be NOT NULL, that's why in EnrollmentKey we added nullable=false for both the columns.
    @EmbeddedId // From
    @JsonProperty("id")
    @JsonAlias({"ID", "Id"})
    private EnrollmentKey id;

    @JsonProperty("enrolled_on")
    @JsonAlias({"ENROLLED_ON", "EnrolledOn", "enrolledOn"})
    @Column(name = "enrolled_on", nullable = false)
    private LocalDate enrolledOn;
}

/*
{
  "id": { "student_id": 1, "course_id": 101 },
  "enrolled_on": "2026-12-17"
}
 */