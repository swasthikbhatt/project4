package com.example.project4.controller;

import com.example.project4.entity.Parent;
import com.example.project4.service.ParentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.history.Revisions;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wisconsin-madison/parents")
public class ParentController
{
    public final ParentService parentService;

    @Autowired
    public ParentController(ParentService parentService)
    {
        this.parentService = parentService;
    }

    // http://localhost:8081/wisconsin-madison/parents/createParent
    @PostMapping("/createParent")
    public ResponseEntity<Parent> createParent(@Valid @RequestBody Parent parent)
    {
        Parent parentObj = parentService.createParent(parent);
        return ResponseEntity.status(HttpStatusCode.valueOf(201))   // status line: 201
                .body(parentObj); // response body
    }

    // http://localhost:8081/wisconsin-madison/parents/getParentByIdUsingPathVariableWay1/1
    @GetMapping("/getParentByIdUsingPathVariableWay1/{id}")
    public ResponseEntity<Parent> getParentByIdUsingPathVariableWay1(@PathVariable Long id)
    {
        Parent parent = parentService.getParentById(id);
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(parent); // status line: 200
    }

    // http://localhost:8081/wisconsin-madison/parents/getParentByIdUsingPathVariableWay2/1
    @GetMapping("/getParentByIdUsingPathVariableWay2/{parentId}")
    public ResponseEntity<Parent> getParentByIdUsingPathVariableWay2(@PathVariable("parentId") Long id)
    {
        Parent parent = parentService.getParentById(id);
        return ResponseEntity.ok(parent); // status line: 200
    }

    // http://localhost:8081/wisconsin-madison/parents/getAllParents
    @GetMapping("/getAllParents")
    public ResponseEntity<List<Parent>> getAllParents()
    {
        List<Parent> parents = parentService.getAllParents();
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(parents); // status line: 200
    }

    // http://localhost:8081/wisconsin-madison/parents/getParentHistory/1
    @GetMapping("/getParentHistory/{parentId}")
    public ResponseEntity<?> getParentHistory(@PathVariable Long parentId)
    {
        Revisions<Integer, Parent> revisions =  parentService.getParentHistory(parentId);
        return ResponseEntity.ok(revisions);
    }

    // http://localhost:8081/wisconsin-madison/parents/updateParentOccupation/1?occupation=Engineer
    @PatchMapping("/updateParentOccupation/{id}")
    public ResponseEntity<Parent> updateParentOccupation(@PathVariable Long id, @RequestParam String occupation)
    {
        Parent updatedParentAfterUpdate = parentService.updateParentOccupation(id, occupation);
        return ResponseEntity.ok(updatedParentAfterUpdate);
    }

    // http://localhost:8081/wisconsin-madison/parents/updateParentOccupationAlongWithOccupationLevel/1?occupationName=Engineer&occupationLevel=5
    @PatchMapping("/updateParentOccupationAlongWithOccupationLevel/{parentId}")
    public ResponseEntity<Parent> updateParentOccupationAlongWithOccupationLevel(@PathVariable("parentId") Long id, @RequestParam String occupationName, @RequestParam Integer occupationLevel)
    {
        Parent updatedParent = parentService.updateParentOccupationAlongWithOccupationLevel(id, occupationName, occupationLevel);
        return ResponseEntity.ok(updatedParent);
    }

    // http://localhost:8081/wisconsin-madison/parents/deleteParent?id=7
    @DeleteMapping("/deleteParent")
    public ResponseEntity<String> deleteParent(@RequestParam Long id)
    {
        parentService.deleteParent(id);
        return ResponseEntity.ok("Parent deleted successfully"); // If you are not returning anything using 204(NO_CONTENT) not 200(OK).
    }

    // http://localhost:8081/wisconsin-madison/parents/getAllSoftDeletedParents
    @GetMapping("/getAllSoftDeletedParents")
    public ResponseEntity<List<Parent>> getAllSoftDeletedParents()
    {
        List<Parent> parents = parentService.getAllSoftDeletedParents();
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(parents);
    }

    // http://localhost:8081/wisconsin-madison/parents/getAllSoftDeletedParentsWithoutNativeQuery
    @GetMapping("/getAllSoftDeletedParentsWithoutNativeQuery")
    public ResponseEntity<List<Parent>> getAllSoftDeletedParentsWithoutNativeQuery()
    {
        List<Parent> parents = parentService.getAllSoftDeletedParentsWithoutNativeQuery();
        return ResponseEntity.status(HttpStatusCode.valueOf(200)).body(parents);
    }
}