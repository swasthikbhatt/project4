package com.example.project4.service;

import com.example.project4.entity.Parent;
import org.springframework.data.history.Revisions;

public interface ParentService
{
    Parent createParent(Parent parent);
    Revisions<Integer, Parent> getParentHistory(Long parentId);
}
