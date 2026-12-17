package com.example.project4.entity;

import com.example.project4.audit.Auditable;
import com.example.project4.convertor.GenderConvertor;
import com.example.project4.enums.Gender;
import com.example.project4.enums.StudentStatus;
import com.example.project4.validation.StudentMajorProjectTitleValidation;
import com.example.project4.validation.ValidStudentAge;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;
import org.hibernate.validator.constraints.URL;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/* First, understand the requirement
Your database table is: class_of_2025.students_info, You have two soft-delete columns:
student_id	student_first_name	is_deleted	deleted_at
1	        Rahul	            false	    NULL
2	        Priya	            true	    2026-12-01
3	        Amit	            false	    NULL
4	        Sneha	            true	    2026-12-02
You don't physically delete a student.
Instead, when you delete a student, your @SQLDelete executes: UPDATE class_of_2025.students_info SET is_deleted = true, deleted_at = now() WHERE student_id = ?;

Now imagine you call: studentRepository.findAll()
Without a filter, Hibernate can return all four students, including deleted ones.
But normally, you want only active students.
This is where @FilterDef and @Filter come into play.

Think of @FilterDef as declaring or defining a filter.
It tells Hibernate:
- The filter's name is studentEntitySoftDeleteFilter. This is the unique name of your filter. You will use this exact name when enabling or disabling it:
- This filter accepts a parameter called isDeleted.
- The parameter's Java type is Boolean.

Think of @Filter as attaching the filter condition to your entity.
name = "studentEntitySoftDeleteFilter", This connects the filter to the definition you created using @FilterDef. Both names must match.
condition = "is_deleted = :isDeleted" It tells Hibernate which SQL condition to apply.
Let's break it down:
Part	    Meaning
is_deleted	Database column in students_info
=	        SQL equality operator
:isDeleted	Parameter whose value you supply in Java

Notice the difference:
- is_deleted is the actual PostgreSQL column name.
- isDeleted is the Java filter parameter name.
The colon : tells Hibernate that isDeleted is a parameter.

For example, if you enable the filter with:
session.enableFilter("studentEntitySoftDeleteFilter").setParameter("isDeleted", false);
Hibernate applies the condition: is_deleted = false

If you enable it with:
session.enableFilter("studentEntitySoftDeleteFilter").setParameter("isDeleted", true);
Hibernate applies:is_deleted = true

applyToLoadByKey = true is a Hibernate-specific setting that tells Hibernate:
"Apply this filter not only to normal queries like findAll(), but also when loading an entity directly using its primary key."
 */
@SQLDelete(sql = "UPDATE class_of_2025.students_info SET is_deleted = true, deleted_at = now() WHERE student_id = ?")
@FilterDef(name = "studentEntitySoftDeleteFilter", parameters = @ParamDef(name = "isDeleted", type = Boolean.class), applyToLoadByKey = true)
@Filter(name = "studentEntitySoftDeleteFilter", condition = "is_deleted = :isDeleted")
@ValidStudentAge // Custom validation annotation to validate the age of the student based on their date of birth. It ensures that the age field is consistent with the calculated age from the date of birth.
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
   The schema must already exist. class_of_2025 has to be created in PostgreSQL first. Hibernate's ddl-auto creates tables but usually does not create the schema.
   How to name constraints?
   Type	    Pattern	                    Example
   Primary  key	pk_<table>	            pk_student
   Unique	uk_<table>_<col1>_<col2>	uk_student_email_course
   Foreign  key	fk_<table>_<col>	    fk_student_course
   Index	idx_<table>_<col1>_<col2>	idx_student_email
   uk_students_info_student_first_name_student_last_name_student_date_of_birth is 75 characters. Postgres silently truncates identifiers to 63, so the real constraint becomes uk_students_info_student_first_name_student_last_name_student_d.
   */
@Table(name = "students_info", schema = "class_of_2025", uniqueConstraints = {@UniqueConstraint(name = "uk_students_info_student_social_security_number", columnNames = {"student_social_security_number"}), @UniqueConstraint(name = "uk_students_info_student_first_name_last_name_date_of_birth", columnNames = {"student_first_name", "student_last_name", "student_date_of_birth"})}, indexes = {@Index(name = "idx_students_info_student_last_name", columnList = "student_last_name")})
@NoArgsConstructor
@AllArgsConstructor
/* toBuilder = true
Now suppose you already have an object: Parent parent = Parent.builder().id(1L).parentName("John").build();

You want to create another object using the existing values but change only the name.
With toBuilder = true:
Parent updatedParent = parent.toBuilder()
        .parentName("David")
        .build();
The new object will contain:
- id = 1
- parentName = David
Other existing values are copied into the new builder unless you change them.
 */
@SuperBuilder(toBuilder = true)
// Without @Accessors(chain = true) : Parent parent = new Parent(); parent.setParentName("John"); parent.setRelationship("Father"); Each setter is called separately.
// With @Accessors(chain = true) : Parent parent = new Parent().setParentName("John").setRelationship("Father"); Each setter returns the object itself, allowing you to chain multiple setter calls together in a single statement.
@Accessors(chain = true) // @Accessors(chain = true) It is a Lombok annotation that allows you to chain setter methods when assigning values to an object.
@Getter
@Setter
@ToString(callSuper = true) // callSuper = true makes Lombok include the superclass's toString() output in the child's. Without it, Lombok prints only the fields declared in Parent itself.
@EqualsAndHashCode(callSuper = false)
/* Student object
   ├── Student's own fields   (id, firstName, email, ...)
   └── Parent's fields        (createdBy, createdAt, ...)
   When Lombok writes equals() for Student, it has to decide: should I also check the parent's part? callSuper is that decision.
   the two choices:
   callSuper = false: "Compare only Student's own fields. Ignore the parent's part."
   callSuper = true: "First ask the parent whether they are equal. Then compare Student's own fields."*/
public class Student extends Auditable implements Serializable
{
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_seq")
    @SequenceGenerator(name = "student_seq", sequenceName = "student_sequence", schema = "project4_sequences", initialValue = 1, allocationSize = 50) // The @SequenceGenerator annotation is used to define a sequence generator for generating unique values for the primary key. It specifies the name of the generator, the name of the database sequence, and the allocation size (the number of values to be preallocated). In this case, we are using a sequence named student_sequence with an allocation size of 1.
    @Column(name = "student_id") // Maps the id field to the student_id column in the students table, The @Column annotation is used to specify the mapping between the entity field and the database column. It allows you to customize the column name, data type, constraints, and other properties.
    private Long id; // Unique identifier for the student

    @NotBlank(message = "First name is mandatory")
    @Size(min = 2, max = 50, message = "First name must be 2-50 characters")
    // @JsonProperty("first_name") (Both input and output) means while accepting the JSON request body, it will look for the property first_name and map it to the firstName field in the Student class. Similarly, when sending a JSON response, it will convert the firstName field back to first_name in the JSON output.
    // JsonAlias("FIRST_NAME", "FirstName") (Only input) means while accepting the JSON request body, it will look for the property FIRST_NAME or FirstName and map it to the firstName field in the Student class. It allows you to accept multiple possible names for the same field during deserialization.
    @JsonProperty("first_name") // Maps the firstName field to the first_name property in JSON. It allows you to customize the property name used during serialization and deserialization.
    @JsonAlias({"FIRST_NAME", "FirstName"}) // Accepts multiple possible names for the same field during deserialization. It allows you to specify alternative names that can be used in the JSON input to map to the same field in the Java class.
    @Column(name = "student_first_name", nullable = false) // In @Table Composite unique constraint (the combination must be unique, not each column alone) is there.
    private String firstName;

    @JsonProperty("last_name") // Maps the lastName field to the last_name property in JSON.
    @JsonAlias({"LAST_NAME", "LastName"}) // Accepts multiple possible names for the same field during deserialization.
    @Column(name = "student_last_name") // In @Table Composite unique constraint (the combination must be unique, not each column alone) is there.
    private String lastName;

    /* @Past / @PastOrPresent They validate that a date or time value is before now (@Past) or before or equal to now (@PastOrPresent). The "now" is taken from the server's clock when validation runs.
       Why it is used For fields that logically can't be in the future:
       date of birth
       joining date, registration date
       transaction date, invoice date
       "last login" or "created at" timestamps
       Without it, a user could send "dob": "2090-01-01" and your API would happily store it.
       Value	    @Past	    @PastOrPresent
       Yesterday	valid	    valid
       Today	    invalid	    valid
       Tomorrow	    invalid	    invalid
       null	        valid	    valid

       @NotNull is a Bean Validation annotation (Java layer). But Hibernate also reads it when it generates the table, so you get NOT NULL in the DB without writing nullable = false.
       When you use spring.jpa.hibernate.ddl-auto=create, create-drop or update, Hibernate builds the DDL from your entity. If Hibernate Validator is on the classpath (it comes with spring-boot-starter-validation), Hibernate applies some validation constraints to the DDL. The setting that controls this is hibernate.validator.apply_to_ddl, and it is true by default.
       Annotation	            Effect on DDL
       @NotNull	                NOT NULL
       @Size(max = 50)	        varchar(50)
       @Length(max = 50)	    varchar(50)
       @Min / @Max	            check constraint (some versions or DBs)
       @Past, @Email, @Pattern	Not applied. These stay Java-only

       That's why @Past didn't add anything to your table, but @NotNull did.
       How to stop it
       Add this to application.properties:spring.jpa.properties.hibernate.validator.apply_to_ddl=false
       Now @NotNull stays Java-only, and the column is nullable unless you write nullable = false.

       What I'd recommend instead
       Keep the default and be explicit, so the intent is clear to anyone reading the entity:
       @NotNull
       @Past(message = "Date of birth must be in the past")
       @Column(name = "student_date_of_birth", nullable = false)
       private LocalDate student_date_of_birth;

       What does Shape.STRING mean?
       JSON supports different value types:
       What does Shape.STRING mean?
       JSON supports different value types:
       Shape	JSON example
       STRING	"2002-05-18"
       NUMBER	20020518
       BOOLEAN	true
       ARRAY	[2002, 5, 18]
       OBJECT	{"year": 2002}
       */
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past") // Backend validation: Date of birth validation for the student, Date of birth must be in the past
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JsonProperty("date_of_birth")
    @JsonAlias({"DATE_OF_BIRTH", "DateOfBirth"})
    @Column(name = "student_date_of_birth") // Date of birth of the student
    private LocalDate student_date_of_birth;

    /* Why length=1 Because the converter changes what goes into the database. Java sees the enum Gender, but the column holds a single-character code:
       Java value	    Stored in DB
       Gender.MALE	    M
       Gender.FEMALE	F
       Gender.OTHER	    O
       null	            NULL
       No @Enumerated(EnumType.ORDINAL) : stores the ordinal (0, 1, 2) as an integer, which breaks if you reorder the enum.
       No @Enumerated(EnumType.STRING): stores the full name (MALE), which needs varchar(6) or more.*/
    @NotNull(message = "Gender cannot be null")
    @Convert(converter = GenderConvertor.class)
    @JsonProperty("gender")
    @JsonAlias({"GENDER", "Gender"})
    @Column(name = "student_gender", nullable = false, length = 1)
    private Gender gender;

    /* Instant: a single point on the universal timeline (UTC). It has no time zone attached, so it means the same moment for everyone.
       LocalDateTime: a date and time on a wall clock, with no zone. "2026-12-01 10:30" could be 10:30 in Bengaluru or 10:30 in London, and the value alone doesn't say which.
       Here is why that matters. Suppose your server runs in Bengaluru (UTC+5:30) and you later move it to a cloud server in UTC:
       Stored           value	                Meaning
       Instant          2026-12-01T05:00:00Z	Always the same moment. Display it in any zone: 10:30 in Bengaluru, 05:00 in London.
       LocalDateTime    2026-12-01T10:30	    Ambiguous. After moving servers, old and new rows silently mean different moments.
       Rule of thumb
       "When did this happen" (created, updated, logged in): use Instant.
       "A date or time as people write it, not tied to a moment" (a class starts at 09:00, a store opens at 10:00): use LocalDateTime or LocalTime.
       Only a date: use LocalDate.
     */
    @NotNull
    @PastOrPresent(message = "Admission date cannot be in the future")
    @JsonProperty("admission_date")
    @JsonAlias({"ADMISSION_DATE", "AdmissionDate"})
    @Column(name = "student_admission_date")
    private LocalDate admissionDate; // Hibernate creates a Postgres date column. Avoid java.util.Date and Calendar, which are old and confusing.

    @NotNull(message = "Graduation date is required")
    @Future(message = "Expected graduation must be in the future")
    @JsonProperty("expected_graduation_date")
    @JsonAlias({"EXPECTED_GRADUATION_DATE", "ExpectedGraduationDate"})
    @Column(name = "student_expected_graduation_date")
    private LocalDate expectedGraduationDate;

    @FutureOrPresent(message = "Fee due date cannot be in the past")
    @JsonProperty("fee_due_date")
    @JsonAlias({"FEE_DUE_DATE", "FeeDueDate"})
    @Column(name = "student_fee_due_date")
    private LocalDate feeDueDate;

    @NotNull(message = "Age is required")
    @Min(value = 6, message = "Minimum age must be greater than or equal to 6") // Backend validation: Minimum age validation for the student
    @Max(value = 100, message = "Maximum age must be less than or equal to 100") // Backend validation: Maximum age validation for the student
    @JsonProperty("age")
    @JsonAlias({"AGE", "Age"})
    @Column(name = "student_age", nullable = false) // Age of the student,
    private int age;

    // In PostgreSQL you can add many NULLs to a unique column, not just one. Your table has a plain UNIQUE (student_roll_number), and Postgres treats each NULL as a different, unknown value, so two NULLs never count as duplicates.
    @NotNull(message = "Roll number is required")
    @Positive(message = "Roll number must be greater than 0") // Backend validation: Roll number validation for the student, Roll number should be positive and greater than 0
    @JsonProperty("roll_number")
    @JsonAlias({"ROLL_NUMBER", "RollNumber"})
    @Column(name = "student_roll_number", unique = true, columnDefinition = "int check (student_roll_number > 0)") // Unique roll number for the student
    private int rollNumber;

    // @NotBlank means "not null, and not empty or only spaces", so it includes the null check. Hibernate reads it when generating the DDL and adds NOT NULL, even though you didn't write nullable = false.
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email should be valid")
    @JsonProperty("email")
    @JsonAlias({"EMAIL", "Email"})
    @Column(name = "student_email", unique = true)
    private String email;

    // @Column(length = 9) --> @Column(length = 9) tells Hibernate the maximum column length should be 9 characters when generating the database schema. If you don't specify length = 9, Hibernate uses the default column length of 255 for a String field when generating the schema.
    @Size(min = 9, max = 9, message = "SSN must contain exactly 9 characters") // @Size(min = 9, max = 9) validates that a field contains exactly 9 characters. It checks the length of the value, not what those characters are. Validation happens before the data is stored in the database, but there is one important thing: simply writing @Size, @Pattern, or @NotBlank in your Entity does not automatically execute validation. You must trigger validation using @Valid. @Size(min = 9, max = 9) on the SSN is redundant. Your @Pattern (^[A-Za-z]{3}[0-9]{6}$) already forces exactly 9 characters, so you can delete @Size.
    @Pattern(regexp = "^[A-Za-z]{3}[0-9]{6}$", message = "SSN must contain 3 alphabets followed by 6 digits") // ^ means Start of input and $ means End of input
    @NotBlank(message = "SSN cannot be blank")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonProperty(value = "ssn_number", access = JsonProperty.Access.WRITE_ONLY) // access = JsonProperty.Access.WRITE_ONLY means the field is only used for deserialization (reading from JSON input) and will not be included in the serialized JSON output. It prevents exposing sensitive information like SSN in API responses.
    @JsonAlias({"SSN_NUMBER", "SsnNumber"})
    @Column(name = "student_social_security_number", nullable = false, length = 9) // Social Security Number, which is sensitive information and should be handled carefully, We can use @Column(unique = true) but we did not use it as we have mentioned it in @Table annotation i.e. uniqueConstraints = @UniqueConstraint(columnNames = {"email"})
    private String ssnNumber;

    @PositiveOrZero(message = "Total marks in all subjects should be positive or zero") // Backend validation: Total marks in all subjects should be positive or zero
    @JsonProperty("total_marks_in_all_subjects")
    @JsonAlias({"TOTAL_MARKS_IN_ALL_SUBJECTS", "TotalMarksInAllSubjects"})
    @Column(name = "student_total_marks_in_all_subjects")
    private int totalMarksInAllSubjects;

    /*
        Password	    Stored length
        8 characters	48
        20 characters	64
        100 characters	172
     */
    // @Convert(converter = EncryptedStringConverter.class)
    @NotBlank(message = "College portal password cannot be blank") // Backend validation: College
    @ToString.Exclude // Exclude the collegePortalPassword field from the generated toString() method to avoid exposing sensitive information
    @EqualsAndHashCode.Exclude // Exclude it from equals/hashCode if you use Lombok's @Data: add @EqualsAndHashCode.Exclude.
    @JsonProperty(value = "college_portal_password", access = JsonProperty.Access.WRITE_ONLY)
    @JsonAlias({"COLLEGE_PORTAL_PASSWORD", "CollegePortalPassword"})
    @Column(name = "student_college_portal_password", nullable = false)//, length = 512) // Password for the college portal, which is sensitive information and should be handled carefully
    private String collegePortalPassword;

    @JsonProperty(value = "bio")
    @JsonAlias({"BIO", "Bio"})
    @Column(name = "student_bio", columnDefinition = "text") // columnDefinition lets you write the exact SQL column type and options yourself, instead of letting Hibernate choose them. Hibernate pastes your text directly into the CREATE TABLE statement. Without it, a String becomes varchar(255). With it, you get text. It is database-specific. jsonb works in PostgreSQL but fails in MySQL. If you switch databases, these strings can break, so your entity is less portable.
    private String studentBio; // Bio of the student, which can be a large text field, so we use columnDefinition = "text" to specify that it should be stored as a TEXT type in the database.

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is mandatory")
    @JsonProperty(value = "status")
    @JsonAlias({"STATUS", "Status"})
    @Column(name = "student_status", nullable = false, length = 20)
    private StudentStatus status = StudentStatus.ACTIVE;   // default value in Java

    @Enumerated(EnumType.ORDINAL)
    @NotNull(message = "Status is mandatory")
    @JsonProperty(value = "status_ordinal")
    @JsonAlias({"STATUS_ORDINAL", "StatusOrdinal"})
    @Column(name = "student_status_ordinal", nullable = false)
    private StudentStatus statusOrdinal = StudentStatus.ACTIVE;   // default value in Java

    @JsonProperty(value = "cultural_activities_status")
    @JsonAlias({"CULTURAL_ACTIVITIES_STATUS", "CulturalActivitiesStatus"})
    @Column(name = "student_cultural_activities_status", length = 20)
    @ColumnDefault("'ACTIVE'")
    private String culturalActivitiesStatus = "ACTIVE"; // Status of the student in cultural activities, default value is 'ACTIVE'

    /* precision = 10 is the total number of digits, before and after the decimal point.
       scale = 2 is the number of digits after the decimal point.
       integer = 8 in @Digits is the number of digits before the decimal point only.
       fraction	@Digits (Java validation)	max digits after the decimal point*/
    @DecimalMin("0.00")
    @PositiveOrZero(message = "School fees cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Fees must have at most 8 digits before and 2 after the decimal point")
    @JsonProperty(value = "school_fees")
    @JsonAlias({"SCHOOL_FEES", "SchoolFees"})
    @Column(name = "student_school_fees", precision = 10, scale = 2, columnDefinition = "numeric(10,2)") // Here precision = 10, scale = 2 and columnDefinition = "numeric(10,2) both are same no need to define both, if u define both then columnDefinition = "numeric(10,2) will take precedence over precision and scale.
    private BigDecimal schoolFees;

    // Here along with @AssertTrue, we also use @NotNull to ensure that the consent field is not null. This is because the Bean Validation spec states that most constraints, including @AssertTrue, treat null as "nothing to validate" and let it pass. By adding @NotNull, we enforce that the consent field must be provided and must be true.
    @NotNull(message = "Consent for blood donation is mandatory") // why not null again Because the Bean Validation spec says most constraints, including @AssertTrue, treat null as "nothing to validate" and let it pass. // @AssertTrue private Boolean consent; --> optional field, but if sent it must be true. @NotNull @AssertTrue private Boolean consent; mandatory and must be true
    @AssertTrue(message = "Consent for blood donation must be true") // @AssertTrue is not a column constraint. If you let Hibernate generate the schema, it won't add a CHECK (consent = true) in PostgreSQL. If someone inserts a row directly via SQL, false goes in fine.
    @JsonProperty(value = "consent_for_blood_donation")
    @JsonAlias({"CONSENT_FOR_BLOOD_DONATION", "ConsentForBloodDonation"})
    @Column(name = "student_consent_for_blood_donation", nullable = false) // Consent for blood donation, must be true
    private Boolean consentForBloodDonation; // Consent for blood donation, must be true

    /* @Length vs @Size
       For Strings, they behave the same: both check that the length is within min and max.
       @Length(min = 3, max = 50)   // Hibernate-specific
       @Size(min = 3, max = 50)     // standard Jakarta
     */
    @StudentMajorProjectTitleValidation
    @NotBlank(message = "Major project title cannot be blank")
    @Length(min = 3, max = 100, message = "Major project title must be 3-100 characters")
    @JsonProperty(value = "major_project_title")
    @JsonAlias({"MAJOR_PROJECT_TITLE", "MajorProjectTitle"})
    @Column(name = "student_major_project_title", length = 100) // Major project title of the student, which can be a large text field, so we use columnDefinition = "text" to specify that it should be stored as a TEXT type in the database.
    private String majorProjectTitle;

    /* @Range vs @Min + @Max
       @Range(min = 1, max = 5)     // Hibernate-specific
       @Min(1) @Max(5)              // standard Jakarta
       Same result for numbers: the value must be between 1 and 5, inclusive.
       Differences: @Range is a single annotation with a single message. With @Min + @Max you can give separate messages ("Too low" / "Too high"):
     */
    @Range(min = 1, max = 5, message = "Rating from teachers must be between 1 and 5")
    @JsonProperty(value = "rating_from_teachers")
    @JsonAlias({"RATING_FROM_TEACHERS", "RatingFromTeachers"})
    @Column(name = "student_rating_from_teachers")
    private Integer ratingFromTeachers;

    @URL(message = "Invalid student portfolio link")
    @Size(max = 2048, message = "Portfolio link must be at most 255 characters")
    @JsonProperty(value = "portfolio_link")
    @JsonAlias({"PORTFOLIO_LINK", "PortfolioLink"})
    @Column(name = "student_portfolio_link", length = 2048) // Portfolio link of the student, which should be a valid URL
    private String portfolioLink;

    @URL(protocol = "https", message = "Only https URLs allowed for resume link")
    @Size(max = 2048, message = "Resume link must be at most 2048 characters")
    @JsonProperty(value = "resume_link")
    @JsonAlias({"RESUME_LINK", "ResumeLink"})
    @Column(name = "student_resume_link", length = 2048)
    private String resumeLink;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean isDeleted = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "deleted_at")
    private Instant deletedAt;

    /* All fields of Coordinates will get added to Student entity i.e all fields of Coordinates will added as columns to students_info table.
       Home location: columns are latitude, longitude, altitude, accuracy_meters. */
    @Embedded
    private Coordinates homeCoordinates;

    // School location: same embeddable, so the columns are renamed
    @Embedded
    @AttributeOverrides({@AttributeOverride(name = "latitudeValue", column = @Column(name = "school_latitude", precision = 10, scale = 7)),
                         @AttributeOverride(name = "longitudeValue", column = @Column(name = "school_longitude", precision = 10, scale = 7)),
                         @AttributeOverride(name = "altitudeValue", column = @Column(name = "school_altitude")),
                         @AttributeOverride(name = "accuracyMetersValue", column = @Column(name = "school_accuracy_meters"))})
    private Coordinates schoolCoordinates;

    /* @ElementCollection Tells Hibernate that addresses holds value objects (Address), not separate entities.
       Each address has no @Id, so it isn't tracked on its own. It is stored only as part of its student. If the student is deleted, its addresses go with it. It only exists as part of its student.

       The idea is that Hibernate postpones loading the addresses until you ask for them, and it can only fetch them while the database session is still open.
       When you load a student: Student s = repo.findById(1L); Hibernate runs a query for the students_info row only. It does not run a query for student_address. Instead, s.getAddresses() returns an empty placeholder.
       The real query runs the first time you touch the collection: s.getAddresses().size();   // now Hibernate runs: SELECT * FROM student_address WHERE stu
       What Hibernate puts in the field: When it loads a Student and sees that addresses is lazy, it doesn't fetch the rows. It replaces the collection with a proxy, called a PersistentSet (for a Set; PersistentBag for a List). This is a Hibernate class that wraps a normal HashSet, and it knows which student it belongs to and that it hasn't been loaded yet.
       s.getAddresses()  →  PersistentSet { initialized: false, owner: Student#1 }
       So the placeholder is not empty in the sense of "no addresses". It's "not loaded yet". The database still has the rows.
       When the real data is fetched
       Any operation that needs the contents triggers the load:
       s.getAddresses().size();     // loads
       s.getAddresses().iterator(); // loads
       for (Address a : s.getAddresses()) { ... }  // loads
       Calling getAddresses() alone does not load it. Only using the elements does.

       @CollectionTable(name = "student_address", ...)
       Names the separate table where those address rows are stored.

       Where the error comes from
       That second query needs an open session, which is tied to a transaction. Once the transaction ends, the session is closed.

       @Service
       public class StudentService
       {
           @Transactional(readOnly = true)
           public Student get(Long id)
           {
               return repo.findById(id);      // transaction ends when this method returns
           }
       }

       // somewhere else, e.g. a main method or test:
       Student s = service.get(1L);
       s.getAddresses().size();               // LazyInitializationException: session is closed

       Three ways to fix it
       1. Access the collection inside the transaction
       @Transactional(readOnly = true)
       public Student get(Long id)
       {
            Student s = repo.findById(id);
            s.getAddresses().size();           // force loading while the session is open
            return s;
       }

       2. Fetch it in the same query with JOIN FETCH
       @Query("SELECT s FROM Student s LEFT JOIN FETCH s.addresses WHERE s.id = :id")
       Student findWithAddresses(@Param("id") Long id);
       One SQL query loads the student and the addresses together. This is usually the cleanest choice.

       3. Return a DTO instead of the entity
       Copy the data into a plain object inside the transaction, and return that. The entity never leaves the service, so there is nothing lazy to fail later.
     */


       /* joinColumns = @JoinColumn(name = "student_id")
       Creates the column in student_address that points back to the student. This is the foreign key.
       student_address links each address row to its student through the student_id foreign key: students_info.id  ←──  student_address.student_id

       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "house_no", "pin_code"})
       Adds a database rule: the combination of student, house number and pin code must be unique. So one student can't have two addresses with the same house number and pin code. This is not a primary key.
       The rule is added to the child table, student_address, not to students_info.

       private Set<Address> addresses = new HashSet<>();
       Uses a Set, so there are no duplicate elements in Java. It is initialized so it's never null, which avoids a NullPointerException when you call addresses.add(...).

       Rule of thumb
       Use @ElementCollection when the children are just data that belongs to the parent and has no life of its own.
       Use @OneToMany when the children need to be managed, queried or referenced independently.
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Aspect                    | @ElementCollection                  | @OneToMany                                    |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Child class               | @Embeddable                         | @Entity                                       |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Child has @Id             | No                                  | Yes                                           |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Child table               | student_address, no PK by default   | address, has its own PK                       |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Foreign key               | In the collection table             | In the child table, via @ManyToOne            |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Child has own repository  | No                                  | Yes                                           |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Update one child          | Rewrites the collection             | Updates one row                               |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Child shared with others  | No                                  | Yes                                           |
        +---------------------------+-------------------------------------+-----------------------------------------------+
        | Typical use               | Addresses, phone numbers, tags      | Orders, courses, comments                     |
        +---------------------------+-------------------------------------+-----------------------------------------------+
     */
    @ElementCollection // @ElementCollection(fetch = FetchType.LAZY) explicit, optional, it's the default
    @CollectionTable(name = "student_address",
                     joinColumns = @JoinColumn(name = "student_id"),
                     uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "house_no", "pin_code"}))
    @Builder.Default // Lombok's @Builder ignores field initializers unless this is present, so Student.builder().build() would set addresses to null.  Student s = Student.builder().name("Asha").build(); s.getAddresses(); is null, not an empty HashSet
    @ToString.Exclude // stops toString() from loading the lazy collection
    @EqualsAndHashCode.Exclude // equals() and hashCode() read the fields too, which has the same loading problem. A collection that changes also makes the object's hash code unstable, which breaks it inside hash-based sets and maps.
    private Set<Address> addresses = new HashSet<>();

    /* Order of events for a POST request
       Jackson reads the JSON and sets the fields (admissionDate, expectedGraduationDate, ...).
       @Valid triggers the validator.
       The validator checks the field annotations (@NotNull, @Future, ...).
       It also finds isGraduationAfterAdmission(), because the name starts with is and takes no arguments, so it counts as a property. It calls the method and checks that the result is true.
       If the result is false, the validator creates an error: field graduationAfterAdmission, message "Graduation date must be after admission date".
       If any validation fails, Spring throws MethodArgumentNotValidException and returns 400. Your controller body never runs.*/
    @AssertTrue(message = "Graduation date must be after admission date")
    public boolean isGraduationAfterAdmission()
    {
        if (admissionDate == null || expectedGraduationDate == null) return true;
        return expectedGraduationDate.isAfter(admissionDate);
    }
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

/*
{
  "first_name": "Swathi",
  "last_name": "Bhat",
  "date_of_birth": "1998-08-28",
  "gender": "FEMALE",
  "admission_date": "2026-12-01",
  "expected_graduation_date": "2029-01-30",
  "fee_due_date": "2028-01-30",
  "age": 28,
  "roll_number": 702,
  "email": "swasthibhatt@gmail.com",
  "ssn_number": "ABC123123",
  "total_marks_in_all_subjects": 450,
  "college_portal_password": "Swathi@123",
  "bio": "Computer Science student interested in Java, Spring Boot, React and AWS.",
  "status": "GRADUATED",
  "status_ordinal": "ON_LEAVE",
  "cultural_activities_status": "INACTIVE",
  "school_fees": 45000.00,
  "consent_for_blood_donation": true,
  "major_project_title": "MCQ Website",
  "rating_from_teachers": 5,
  "portfolio_link": "https://example.com/swasthik",
  "resume_link": "https://example.com/swasthik-resume.pdf",
  "homeCoordinates":
  {
    "latitude": 12.9716,
    "longitude": 77.5946,
    "altitude": 920.0,
    "accuracy_meters": 5.0
  },
  "schoolCoordinates":
  {
    "latitude": 12.9352,
    "longitude": 77.6245,
    "altitude": 910.0,
    "accuracy_meters": 8.0
  },
  "addresses":
  [
    {
      "houseNo": "12",
      "street": "MG Road",
      "city": "Bengaluru",
      "state": "Karnataka",
      "pinCode": "560001"
    },
    {
      "houseNo": "45",
      "street": "5th Cross",
      "city": "Mysuru",
      "state": "Karnataka",
      "pinCode": "570001"
    }
  ]
}
*/