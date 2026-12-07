package com.example.project4.repository;

import com.example.project4.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

/** RevisionRepository<Parent, Long, Integer>
 * Type	            Meaning	                    Your example
 * First: Parent	Entity being audited	    Parent.java
 * Second: Long	    Primary key datatype	    private Long id
 * Third: Integer	Revision number datatype	REV column
 *
 * REV	    REVTSTMP
 * 1	    1796121000000
 * 2	    1796122000000
 * 3	    1796123000000
 * - REV is an integer, so we use Integer.
 * - REVTSTMP is a timestamp, represented as a Long in the default revision entity.
 */
public interface ParentRepository extends JpaRepository<Parent, Long>, RevisionRepository<Parent, Long, Integer>
{
    @Query(value = "SELECT * FROM parents_of_2025.parents_info WHERE is_deleted = true", nativeQuery = true)
    List<Parent> findAllSoftDeletedParents();

    // same as @Query(value = "SELECT * FROM parents_of_2025.parents_info WHERE is_deleted = true", nativeQuery = true)
    List<Parent> findByIsDeletedIsTrue();
}