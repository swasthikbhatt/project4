package com.example.project4.controller;

import com.example.project4.entity.Parent;
import com.example.project4.service.ParentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wisoconsin-madison/parents")
public class ParentController
{
    public final ParentService parentService;

    @Autowired
    public ParentController(ParentService parentService)
    {
        this.parentService = parentService;
    }

    @PostMapping("/createParent")
    public ResponseEntity<Parent> createParent(@Valid @RequestBody Parent parent)
    {
        Parent parentObj = parentService.createParent(parent);
        return ResponseEntity.status(HttpStatusCode.valueOf(201))   // status line: 201
                .body(parentObj); // response body
    }
}