package com.example.project4.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString
@EqualsAndHashCode // Required for @EmbeddedId: Hibernate compares keys with equals/hashCode.
public class EnrollmentKey implements Serializable
{
    private static final long serialVersionUID = 1L;

    @JsonProperty("student_id")
    @JsonAlias({"STUDENT_ID", "StudentId", "studentId"})
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @JsonProperty("course_id")
    @JsonAlias({"COURSE_ID", "CourseId", "courseId"})
    @Column(name = "course_id", nullable = false)
    private Long courseId;
}