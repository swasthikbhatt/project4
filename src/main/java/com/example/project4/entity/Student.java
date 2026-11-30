package com.example.project4.entity;

import com.example.project4.enums.StudentStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/* POJO(Plain Old Java Object) class representing a Student entity in the database.
   An entity (@Entity) is not a Spring bean at all. Spring doesn't create or manage it; Hibernate/JPA does. That's why you never @Autowired an entity. You create it with new Student() or get it from the repository.
   here StudentEntity is not a bean name. They're two different things:
   @Entity(name = "StudentEntity") is the JPA entity name. It's only used inside JPQL/HQL queries (select s from StudentEntity s). Spring's container doesn't know about it.
   Bean name belongs to Spring stereotypes like @Component, @Service, @Repository, @Controller and @Bean
   JPQL must now use the entity name, not the class name --> @Query("select s from StudentEntity s where s.name = :name")
   Requirements for an @Entity class
   1) It must have a no-arg constructor (public or protected). When Hibernate loads a row from the database, it doesn't know your constructor parameters. It does roughly calls noargs constructor using the reflection: Student s = Student.class.getDeclaredConstructor().newInstance(); then sets fields one by one: s.id = 1, s.name = "Swasthik", ... So it first creates an empty object, then fills in the fields using reflection. Without a no-arg constructor, it has no way to create the object. Why protected is enough: Hibernate uses reflection, so it can access non-public constructors. Making it protected stops other developers from creating half-empty objects in your own code.
   2) It can't be final (Hibernate needs to proxy it). // https://docs.google.com/presentation/d/1EYE5dLzw8GdKca4Ue_5rp9g2QzNF40kzOjXDvUHG33s/edit?slide=id.h2fdea901fbd45b5e_19_65#slide=id.h2fdea901fbd45b5e_19_65
   3) It must have an @Id field.*/
@Entity(name = "StudentEntity")
/* In JPA/Hibernate, @Table is optional. By default, Hibernate derives a table name from the entity name by using some naming statergy and map it. Note that with Spring Boot, the default naming strategy (CamelCaseToUnderscoresNamingStrategy) converts camelCase to snake_case. So a class EmployeeDetails(this is pascal case or also called as upper camel case) maps to the table employee_details. @Table lets you explicitly specify it.
   schema = "class_of_2025" tells Hibernate which database schema the table lives in. A schema is a namespace inside a database that groups tables (and other objects) together. uk_ means unique key, i.e. unique constraint. The uniqueConstraints attribute allows you to define one or more unique constraints on the table. Each unique constraint is represented by a @UniqueConstraint annotation, which specifies the name of the constraint and the column(s) that should be unique. In this case, we have two unique constraints: one for the uk_social_security_number column and another for the combination of first_name and last_name columns.
   The schema must already exist. class_of_2025 has to be created in PostgreSQL first. Hibernate's ddl-auto creates tables but usually does not create the schema. */
@Table(name = "students", schema = "class_of_2025", uniqueConstraints = {@UniqueConstraint(name = "uk_students_ssn", columnNames = {"student_social_security_number"}), @UniqueConstraint(name = "uk_students_full_name", columnNames = {"student_first_name", "student_last_name", "student_date_of_birth"})}, indexes = {@Index(name = "idx_students_last_name", columnList = "student_last_name")})
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class Student implements Serializable
{
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "student_id") // Maps the id field to the student_id column in the students table, The @Column annotation is used to specify the mapping between the entity field and the database column. It allows you to customize the column name, data type, constraints, and other properties.
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_seq")
    @SequenceGenerator(name = "student_seq", sequenceName = "student_sequence", initialValue = 1, allocationSize = 50) // The @SequenceGenerator annotation is used to define a sequence generator for generating unique values for the primary key. It specifies the name of the generator, the name of the database sequence, and the allocation size (the number of values to be preallocated). In this case, we are using a sequence named student_sequence with an allocation size of 1.
    private Long id; // Unique identifier for the student

    @Column(name = "student_first_name", nullable = false) // In @Table Composite unique constraint (the combination must be unique, not each column alone) is there.
    @NotBlank(message = "First name is mandatory")
    private String firstName;

    @Column(name = "student_last_name") // In @Table Composite unique constraint (the combination must be unique, not each column alone) is there.
    private String lastName;

    @Column(name = "student_date_of_birth") // Date of birth of the student
    private LocalDate student_date_of_birth;

    @Column(name = "student_age")
    @Min(value = 6, message = "Minimum age must be greater than or equal to 6") // Backend validation: Minimum age validation for the student
    @Max(value = 100, message = "Maximum age must be less than or equal to 100") // Backend validation: Maximum age validation for the student
    private int age;

    @Column(name = "student_roll_number", unique = true, columnDefinition = "int check (student_roll_number > 0)") // Unique roll number for the student
    @Positive(message = "Roll number must be greater than 0") // Backend validation: Roll number validation for the student, Roll number should be positive and greater than 0
    private int rollNumber;

    @Column(name = "student_email", unique = true)
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid")
    private String email;

    @Column(name = "student_social_security_number", nullable = false, length = 9) // Social Security Number, which is sensitive information and should be handled carefully, We can use @Column(unique = true) but we did not use it as we have mentioned it in @Table annotation i.e. uniqueConstraints = @UniqueConstraint(columnNames = {"email"})
    // @Column(length = 9) --> @Column(length = 9) tells Hibernate the maximum column length should be 9 characters when generating the database schema. If you don't specify length = 9, Hibernate uses the default column length of 255 for a String field when generating the schema.
    @Size(min = 9, max = 9, message = "SSN must contain exactly 9 characters") // @Size(min = 9, max = 9) validates that a field contains exactly 9 characters. It checks the length of the value, not what those characters are. Validation happens before the data is stored in the database, but there is one important thing: simply writing @Size, @Pattern, or @NotBlank in your Entity does not automatically execute validation. You must trigger validation using @Valid. @Size(min = 9, max = 9) on the SSN is redundant. Your @Pattern (^[A-Za-z]{3}[0-9]{6}$) already forces exactly 9 characters, so you can delete @Size.
    @Pattern(regexp = "^[A-Za-z]{3}[0-9]{6}$", message = "SSN must contain 3 alphabets followed by 6 digits") // ^ means Start of input and $ means End of input
    @NotBlank(message = "SSN cannot be blank")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String ssnNumber;

    @Column(name = "student_total_marks_in_all_subjects")
    @PositiveOrZero(message = "Total marks in all subjects should be positive or zero") // Backend validation: Total marks in all subjects should be positive or zero
    private int totalMarksInAllSubjects;

    @Column(name = "student_college_portal_password", nullable = false) // Password for the college portal, which is sensitive information and should be handled carefully
    @ToString.Exclude // Exclude the collegePortalPassword field from the generated toString() method to avoid exposing sensitive information
    @EqualsAndHashCode.Exclude // Exclude it from equals/hashCode if you use Lombok's @Data: add @EqualsAndHashCode.Exclude.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String collegePortalPassword;

    @Column(name = "student_bio", columnDefinition = "text") // columnDefinition lets you write the exact SQL column type and options yourself, instead of letting Hibernate choose them. Hibernate pastes your text directly into the CREATE TABLE statement. Without it, a String becomes varchar(255). With it, you get text. It is database-specific. jsonb works in PostgreSQL but fails in MySQL. If you switch databases, these strings can break, so your entity is less portable.
    private String studentBio; // Bio of the student, which can be a large text field, so we use columnDefinition = "text" to specify that it should be stored as a TEXT type in the database.

    @Enumerated(EnumType.STRING)
    @Column(name = "student_status", nullable = false, length = 20)
    @NotNull(message = "Status is mandatory")
    private StudentStatus status = StudentStatus.ACTIVE;   // default value in Java

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "student_status_ordinal", nullable = false)
    @NotNull(message = "Status is mandatory")
    private StudentStatus statusOrdinal = StudentStatus.ACTIVE;   // default value in Java

    @Column(name = "student_status", columnDefinition = "varchar(20) default 'ACTIVE'")
    private String culturalActivitiesStatus; // Status of the student in cultural activities, default value is 'ACTIVE'

    @Column(name = "student_school_fees", precision = 10, scale = 2, columnDefinition = "numeric(10,2)") // Here precision = 10, scale = 2 and columnDefinition = "numeric(10,2) both are same no need to define both, if u define both then columnDefinition = "numeric(10,2) will take precedence over precision and scale.
    @PositiveOrZero(message = "School fees cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Fees must have at most 8 digits before and 2 after the decimal point")
    private BigDecimal schoolFees;
}

/*
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| Column                          | Indexed?         | Why / where it comes from                            | Extra index needed?          |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_id                      | Yes              | Primary key                                          | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_social_security_number  | Yes              | Unique constraint uk_students_ssn                    | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_email                   | Yes              | unique = true on @Column                             | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_roll_number             | Yes              | unique = true on @Column                             | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_first_name              | Yes (partly)     | First column of uk_students_full_name                | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_last_name               | No               | Second column of composite, so not usable alone      | Yes: idx_students_last_name  |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_date_of_birth           | Partly           | Third column of composite, not usable alone          | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_age                     | No               | Rarely searched alone, few distinct values           | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
| student_college_portal_password | No               | Never used for searching                             | No                           |
+---------------------------------+------------------+------------------------------------------------------+------------------------------+
 */