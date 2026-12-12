package com.example.project4.controller;

import com.example.project4.entity.Student;
import com.example.project4.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller("viewControllerCustomBean")
@RequestMapping("/wisconsin-madison/view/students/")
public class StudentViewController
{
    // Make sure this reference is final, so that no one can modify, also make it private.
    private final StudentService studentService;

    @Autowired // Constructor injection of StudentService
    public StudentViewController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    // http://localhost:8081/wisconsin-madison/view/students/getStudentByIdUsingPathVariableWay1/1
    @GetMapping("/getStudentByIdUsingPathVariableWay1/{id}")
    public String getStudentByIdUsingPathVariableWay1(@PathVariable Long id, Model model)
    {
        Student student = studentService.getStudentById(id);
        model.addAttribute("wisconsinStudent", student);
        return "student-report"; // renders --> resources/templates/student-report.html
    }
}