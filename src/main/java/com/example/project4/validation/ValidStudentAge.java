package com.example.project4.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** Objective is:
 *  Whenever a student is created, Spring Boot should calculate the student's actual age using their date of birth and compare it with the age supplied in the JSON request.
 *  If they match, validation passes. If they don't, the API returns a validation error.
 *  ValidStudentAge.java — defines a custom validation annotation.
 *  StudentAgeValidator.java — contains the actual validation logic.
 *
 *  1. Postman sends JSON  --> date_of_birth: 2003-03-10, age: 22
 *  2. StudentController   --> Receives the request using @Valid @RequestBody Student
 *  3. @ValidStudentAge    --> Tells Bean Validation to execute your custom validator.
 *  4. StudentAgeValidator --> Calculates actual age from DOB and compares it with supplied age.
 *  Age matches            --> Validation passes
 *  Age differs            --> Validation fails
 */
/* You're right. We can generate Javadoc without @Documented. The distinction is that @Documented does not enable Javadoc generation. It controls whether a custom annotation is included in the generated documentation of the elements it annotates.
   Without @Documented You can still:
   - Generate Javadoc.
   - Use @ValidStudentAge in your Student entity.
   - Execute custom validation.
   - See the annotation in Java reflection at runtime.
   However, Javadoc won't include @ValidStudentAge in the documented annotations of the Student class.
   With @Documented
   Now Javadoc also includes @ValidStudentAge in the documentation of the annotated Student cl
 */
@Documented
/* @Constraint is provided by Jakarta Bean Validation.
   It tells the validation framework: This annotation represents a validation constraint.
   For example, you already use built-in constraints:@NotNull, @NotBlank, @Email, @Past, @Future
   These annotations have validation logic associated with them.
   But @ValidStudentAge is your own annotation. Java and Bean Validation don't automatically know how to validate it.
   That's where @Constraint comes in.
   validatedBy : This is an attribute of the @Constraint annotation. It specifies which validator class should execute when this constraint is evaluated.
   @Constraint does not itself calculate age or compare DOB.
   It only establishes the connection between your custom annotation and the validator implementation.
   The actual business logic is inside: isValid(Student student, ConstraintValidatorContext context)
 */
@Constraint(validatedBy = StudentAgeValidator.class)
/* ElementType.TYPE means the annotation can be applied to Java types, such as:
   - Classes
   - Interfaces
   - Enums
   - Records
   For example, this is valid:
   @ValidStudentAge public class Student {}
   But this is invalid:
   public class Student { @ValidStudentAge private Integer age; // // Compilation error }
   Why? Because you specified: @Target(ElementType.TYPE) You're allowing the annotation at the class/type level, not the field level.

   ElementType	        Where annotation can be applied
   PACKAGE	            Package
   TYPE	                Class, interface, enum, record
   CONSTRUCTOR	        Constructor
   FIELD	            Instance or static field
   LOCAL_VARIABLE	    Local variable
   METHOD	            Method
   PARAMETER	        Method or constructor parameter
   ANNOTATION_TYPE	    Another annotation
   TYPE_USE	            Wherever a type is used
 */
@Target(ElementType.TYPE)
/* @Retention specifies how long Java should retain an annotation.
   In simple terms: At which stage of the Java program's lifecycle should this annotation still be available?
   Java provides three retention policies.Three Retention Policies
   1. SOURCE (Source code only)
    Annotation is available in the source code but discarded by the compiler. It is not retained in the compiled class file.
    @Retention(RetentionPolicy.SOURCE)
    2. CLASS (Default retention policy)
    Annotation is retained in the compiled .class file, but it is not required to be available through runtime reflection.
    @Retention(RetentionPolicy.CLASS)
    3. RUNTIME (Available at runtime)
    Annotation is retained in the compiled class file and available through Java reflection while the application runs.
    @Retention(RetentionPolicy.RUNTIME)

    Why do we need RUNTIME in your project? Remember our validation flow.
    You put this annotation on your Student entity:
    @Entity @ValidStudentAge public class Student {}
    When your application receives a request, Bean Validation needs to discover @ValidStudentAge on the Student class.
    It can inspect the annotation at runtime because you declared: @Retention(RetentionPolicy.RUNTIME)
    For example, Java reflection can inspect it:
    boolean present = Student.class.isAnnotationPresent(ValidStudentAge.class);
    System.out.println(present);
    Output: true
    If you used RetentionPolicy.SOURCE, the annotation wouldn't be available for this runtime inspection.
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidStudentAge // This is the syntax used to declare a custom annotation in Java.
{
    // These three methods are mandatory elements of a custom Bean Validation annotation.
    String message() default "Age does not match date of birth"; // defines the default validation error message.
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}