package com.example.project4.controller;

import com.example.project4.aspect.LegacyProject;
import com.example.project4.dto.StudentRequestDTO;
import com.example.project4.dto.StudentResponseDTO;
import com.example.project4.entity.Student;
import com.example.project4.enums.StudentStatus;
import com.example.project4.service.NotificationService;
import com.example.project4.service.SharedBeanService;
import com.example.project4.service.SharedBeanServiceNew;
import com.example.project4.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** @RestController = @Controller + @RequestBody
 *  @Controller tells MVC that this class will handle http requests.
 *  @RequestBody will serialize return value directly into HTTP JSON body/ No need to resolve any views.
 *  client send request -> Apache tomcat -> Filters if configured likes CorsFilter, AuthFilter, LogFilter -> DispatcherServlet -> HandlerMapping create table from scanning beans from IOC container -> HandlerMapping find incoming url with method mapping, if not found return 404 error.
 *  If correct method found HandlerAdapter will bind PathVariable and RequestParameter from request into methods parameter, and involes the method.
 *  Then controller will do it's work and return a java object.
 *  Since we used @RestController, Now HttpMessageConvertor will convert java object into response body, Generally For Json we us Jackson, we call this as serialization.
 */
@RestController("restControllerCustomBean")
@RequestMapping("/wisconsin-madison/students")
public class StudentController
{
    // Make sure this reference is final, so that no one can modify, also make it private.
    private final StudentService studentService;
    private final NotificationService notificationService;

    @Value("${app.welcome.message}")
    String welcomeMessage;

    @Autowired(required = false)
    private SharedBeanService sharedBeanService;        // sharedBeanService can be null in prod and in no-profile runs

    private final ObjectProvider<SharedBeanServiceNew> sharedBeanServiceNew; // sharedBeanServiceNew can be null when profile is not dev & swagger

    @Autowired // Constructor injection of StudentService
    public StudentController(StudentService studentService, NotificationService notificationService,  ObjectProvider<SharedBeanServiceNew> sharedBeanServiceNew)
    {
        this.studentService = studentService;
        this.notificationService = notificationService;
        this.sharedBeanServiceNew = sharedBeanServiceNew;
    }

    // http://localhost:8081/wisconsin-madison/students/notify
    @GetMapping("/notify")
    public String notifyUser()
    {
        System.out.println(welcomeMessage);
        notificationService.send("Welcome to the student portal...");
        return "done";
    }

    // http://localhost:8081/wisconsin-madison/students/shared
    @GetMapping("/shared")
    public String shared()
    {
        SharedBeanServiceNew b = sharedBeanServiceNew.getIfAvailable();   // null if the bean is absent

        String first  = (sharedBeanService != null) ? sharedBeanService.info() : "SharedBeanService not available";
        String second = (b != null) ? b.info() : "SharedBeanServiceNew not available";
        return first + " | " + second;
    }

    // http://localhost:8081/wisconsin-madison/students/createStudent
    @PostMapping("/createStudent") // Here Received studnet in JSON format in request body and converted to Student object using Jackson library
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student)
    {
        Student studentObj = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED)   // status line: 201
                .body(studentObj); // response body
    }

    // http://localhost:8081/wisconsin-madison/students/getStudentByIdUsingPathVariableWay1/1
    // @PathVariable and @PathVariable(required = true) both are same, as true is by default, no need to mention explicitly.
    @GetMapping("/getStudentByIdUsingPathVariableWay1/{id}")
    public ResponseEntity<Student> getStudentByIdUsingPathVariableWay1(@PathVariable(required = true) Long id)
    {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.status(HttpStatus.OK).body(student); // status line: 200
    }

    // http://localhost:8081/wisconsin-madison/students/getStudentByIdUsingPathVariableWay2/1
    @GetMapping("/getStudentByIdUsingPathVariableWay2/{studentId}")
    public ResponseEntity<Student> getStudentByIdUsingPathVariableWay2(@PathVariable("studentId") Long id)
    {
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student); // status line: 200
    }

    // http://localhost:8081/wisconsin-madison/students/getStudentByEmailUsingRequestParamWay1?email=swasthikbhatt18@gmail.com
    @GetMapping("/getStudentByEmailUsingRequestParamWay1")
    public ResponseEntity<Student> getStudentByEmailUsingRequestParamWay1(@RequestParam String email)
    {
        Student student = studentService.getStudentByEmail(email);
        if (student == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(student);
    }

    // http://localhost:8081/wisconsin-madison/students/getStudentByEmailUsingRequestParamWay2?studentEmail=swasthikbhatt18@gmail.com
    @GetMapping("/getStudentByEmailUsingRequestParamWay2")
    public ResponseEntity<Student> getStudentByEmailUsingRequestParamWay2(@RequestParam("studentEmail") String email)
    {
        Student student = studentService.getStudentByEmail(email);
        if(student == null)
            // return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // status line: 404
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(student);
    }

    // http://localhost:8081/wisconsin-madison/students/getAllStudents
    @GetMapping("/getAllStudents")
    public ResponseEntity<List<Student>> getAllStudents()
    {
        List<Student> students = studentService.getAllStudents();
        return ResponseEntity.status(HttpStatus.OK).body(students); // status line: 200
    }

    /** PUT is generally used to replace an entire resource.
     *  PATCH is used to partially update an existing resource.
     *  Feature	                PUT	                                PATCH
     *  Purpose	                Replace resource	                Partially modify resource
     *  Request body	        Generally complete representation	Only fields to change
     *  Unsent fields	        May be cleared/replaced	            Remain unchanged
     *  HTTP method	            @PutMapping	                        @PatchMapping
     *  Idempotent	            Yes, by HTTP semantics	            Not necessarily
     *  Typical use	            Update entire student	            Update email, age, name, etc.
     *  What does idempotent mean?
     * An operation is idempotent if performing the same request multiple times has the same intended effect as performing it once.
     * For example: PUT /students/1
     * Sending the same complete replacement request five times should leave the resource in the same state.
     * A PATCH operation that increments age by one each time is not idempotent. However, a PATCH that sets age to 29 can be idempotent.
     */
    // http://localhost:8081/wisconsin-madison/students/updateStudent/2
    @PutMapping("/updateStudent/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student updatedStudent)
    {
        Student updatedStudentAfterUpdate = studentService.updateStudent(id, updatedStudent);
        return ResponseEntity.ok(updatedStudentAfterUpdate);
    }

    // http://localhost:8081/wisconsin-madison/students/updateStudentPassword/1?password=Podamale@123
    @PatchMapping("/updateStudentPassword/{id}")
    public ResponseEntity<Student> updateStudentPassword(@PathVariable Long id, @RequestParam String password)
    {
        Student updatedStudent = studentService.updateStudentPassword(id, password);
        return ResponseEntity.ok(updatedStudent);
    }

    // http://localhost:8081/wisconsin-madison/students/deleteStudent?id=1
    @DeleteMapping("/deleteStudent")
    public ResponseEntity<Void> deleteStudent(@RequestParam Long id)
    {
        studentService.deleteStudent(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null); // or ResponseEntity.noContent().build(); http code 204, delete is successful but no content to return.
    }

    // http://localhost:8081/wisconsin-madison/students/getAllDeletedStudents
    @GetMapping("/getAllDeletedStudents")
    public ResponseEntity<List<Student>> getAllDeletedStudents()
    {
        List<Student> students = studentService.getAllDeletedStudents();
        return ResponseEntity.status(HttpStatus.OK).body(students);
    }

    // http://localhost:8081/wisconsin-madison/students/getAllStudentsIncludingDeleted
    @GetMapping("/getAllStudentsIncludingDeleted")
    public ResponseEntity<List<Student>> getAllStudentsIncludingDeleted()
    {
        List<Student> students = studentService.getAllStudentsIncludingDeleted();
        return ResponseEntity.status(HttpStatus.OK).body(students);
    }

    // http://localhost:8081/wisconsin-madison/students/createStudentUsingDTO
    @PostMapping("/createStudentUsingDTO")
    public ResponseEntity<StudentResponseDTO> createStudentUsingDTO(@Valid @RequestBody StudentRequestDTO request)
    {
        StudentResponseDTO response = studentService.createStudentUsingDTO(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // http://localhost:8081/wisconsin-madison/students/recent-students/1
    @GetMapping({"/recent-students", "/recent-students/{id}"})
    public ResponseEntity<?> getStudent(@PathVariable(required = false) Long id)
    {
        if (id == null)
        {
            List<Student> students = studentService.getAllStudents();
            return ResponseEntity.ok(students);
        }
        Student student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    // http://localhost:8081/wisconsin-madison/students/filter?status=INACTIVE
    @GetMapping("/filter")
    public ResponseEntity<List<Student>> filterStudents(@RequestParam(required = false) StudentStatus status)
    {
        List<Student> students;
        if (status == null) students = studentService.getAllStudents();
        else students = studentService.getStudentsByStatus(status);
        return ResponseEntity.ok(students);
    }

    // http://localhost:8081/wisconsin-madison/students/legacyProjectInfo
    @GetMapping("/legacyProjectInfo")
    public ResponseEntity<LegacyProject> legacyProjectInfo()
    {
        return ResponseEntity.status(200).body(studentService.legacyProjectInfo(new LegacyProject()));
    }
}