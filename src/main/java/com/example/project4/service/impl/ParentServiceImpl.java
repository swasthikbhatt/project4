package com.example.project4.service.impl;

import com.example.project4.entity.Parent;
import com.example.project4.exception.ParentNotFoundException;
import com.example.project4.repository.ParentRepository;
import com.example.project4.service.ParentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Override
    public Parent getParentById(Long id)
    {
        return parentRepository.findById(id).orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + id));
    }

    @Override
    public List<Parent> getAllParents()
    {
        return parentRepository.findAll();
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
            System.out.println(parent);
            System.out.println("Revision Number: " + revision.getRequiredRevisionNumber());
            System.out.println("Revision Date: " + revision.getRequiredRevisionInstant()); // revision.getRequiredRevisionInstant() gives you the date and time when that revision was created. Hibernate Envers stores this information in its revision table, which by default is named REVINFO.
            System.out.println("Parent ID: " + parent.getId());
            System.out.println("Parent Name: " + parent.getParentName());
            System.out.println("Gender: " + parent.getGender());
            System.out.println("Relationship: " + parent.getRelationship());
            System.out.println("Occupation: " + parent.getOccupationName());
            System.out.println("Occupation Level: " + parent.getOccupationLevel());
            System.out.println("Average Salary: " + parent.getOccupationAverageSalaryInMarket());
        }
        return revisions;
    }

    @Override
    @Transactional
    public Parent updateParentOccupation(Long id, String occupation)
    {
        Parent existingParent = parentRepository.findById(id).orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + id));
        existingParent.setOccupationName(occupation);
        return parentRepository.save(existingParent);
    }

    @Override
    @Transactional
    public Parent updateParentOccupationAlongWithOccupationLevel(Long id, String occupationName, Integer occupationLevel)
    {
        Parent existingParent = parentRepository.findById(id).orElseThrow(() -> new ParentNotFoundException("Parent not found with ID: " + id));
        existingParent.setOccupationName(occupationName);
        existingParent.setOccupationLevel(occupationLevel);
        return parentRepository.save(existingParent);
    }

    @Override
    @Transactional
    public void deleteParent(Long id)
    {
        if (!parentRepository.existsById(id)) throw new ParentNotFoundException("Parent not found with ID: " + id);
        parentRepository.deleteById(id);
    }

    @Override
    public List<Parent> getAllSoftDeletedParents()
    {
        return parentRepository.findAllSoftDeletedParents();
    }

    @Override
    public List<Parent> getAllSoftDeletedParentsWithoutNativeQuery()
    {
        return parentRepository.findByIsDeletedIsTrue();
    }
}