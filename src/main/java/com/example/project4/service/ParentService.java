package com.example.project4.service;

import com.example.project4.entity.Parent;
import org.springframework.data.history.Revisions;

import java.util.List;

public interface ParentService
{
    Parent createParent(Parent parent);
    Parent getParentById(Long id);
    List<Parent> getAllParents();
    Revisions<Integer, Parent> getParentHistory(Long parentId);
    Parent updateParentOccupation(Long id, String occupation);
    Parent updateParentOccupationAlongWithOccupationLevel(Long id, String occupationName, Integer occupationLevel);
    void deleteParent(Long id);
    List<Parent> getAllSoftDeletedParents();
    List<Parent> getAllSoftDeletedParentsWithoutNativeQuery();
}
