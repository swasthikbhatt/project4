package com.example.project4.service.impl;

import com.example.project4.entity.Parent;
import com.example.project4.repository.ParentRepository;
import com.example.project4.service.ParentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParentServiceImpl implements ParentService
{
    private final ParentRepository parentRepository;

    @Override
    public Parent createParent(Parent parent)
    {
        return parentRepository.save(parent);
    }

    /**
     * Retrieves the revision history of a Parent entity by its ID. Means find all audits or history of a perticular row in the Parent table.
     *
     * @param parentId The ID of the Parent entity.
     * @return A Revisions object containing the revision history of the Parent entity.
     */
    @Override
    public Revisions<Integer, Parent> getParentHistory(Long parentId)
    {
        Revisions<Integer, Parent> revisions = parentRepository.findRevisions(parentId);
        for (Revision<Integer, Parent> revision : revisions)
        {
            Parent parent = revision.getEntity();
            System.out.println("Revision Number: " + revision.getRequiredRevisionNumber());
            System.out.println("Revision Date: " + revision.getRequiredRevisionInstant()); // revision.getRequiredRevisionInstant() gives you the date and time when that revision was created. Hibernate Envers stores this information in its revision table, which by default is named REVINFO.
            System.out.println("Parent Name: " + parent.getParentName());
            System.out.println("Gender: " + parent.getGender());
            System.out.println("Relationship: " + parent.getRelationship());
        }
        return revisions;
    }
}