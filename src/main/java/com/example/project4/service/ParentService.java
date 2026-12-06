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
}
